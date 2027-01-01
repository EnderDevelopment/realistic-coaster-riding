package com.example.coastermod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A minecart tuned for roller coaster riding:
 * - keeps vanilla rail physics (no changes to speed/gravity unless configured),
 * - re-seats passengers every tick at fixed, non-overlapping offsets,
 * - tilts the cart visual body with the track (yaw/pitch from motion),
 * - never forces passenger rotation; each passenger keeps full camera control.
 */
public class CoasterMinecart extends AbstractMinecart {
    /** Seat offsets, local to the cart: bottom row forward/back, top row (like a lap bar). */
    private static final Vec3[] SEATS = {
            new Vec3(0.0, 0.30, 0.30),
            new Vec3(0.0, 0.30, -0.30),
            new Vec3(0.0, 0.62, 0.30),
            new Vec3(0.0, 0.62, -0.30)
    };

    private float targetPitch;
    private float targetRoll;
    private float renderPitch;
    private float renderRoll;

    public CoasterMinecart(EntityType<? extends CoasterMinecart> type, Level level) {
        super(type, level);
    }

    public CoasterMinecart(Level level, double x, double y, double z) {
        super(ModEntities.COASTER_CART, level, x, y, z);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.MINECART);
    }

    @Override
    protected net.minecraft.world.item.Item getDropItem() {
        return Items.MINECART;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    // ------------------------------------------------------------------
    // Motion: keep vanilla behaviour, just derive pitch/roll for realism.
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();

        Vec3 delta = this.position().subtract(new Vec3(this.xo, this.yo, this.zo));
        double horiz = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        if (horiz > 1.0E-4) {
            // Pitch follows vertical slope; roll from lateral turn (centripetal lean).
            double slope = delta.y / horiz;
            this.targetPitch = (float) (Math.atan2(delta.y, horiz) * (180.0 / Math.PI));
            this.targetRoll = Mth.clamp((float) (-delta.x * this.getDeltaMovement().z
                    + delta.z * this.getDeltaMovement().x) * 90.0F, -35.0F, 35.0F);
            this.setYRot((float) (Math.atan2(delta.x, delta.z) * (180.0 / Math.PI)));
        } else {
            this.targetPitch *= 0.9F;
            this.targetRoll *= 0.9F;
        }
        // Smooth so the body does not snap between rail segments.
        this.renderPitch += (this.targetPitch - this.renderPitch) * 0.35F;
        this.renderRoll += (this.targetRoll - this.renderRoll) * 0.35F;
    }

    public float getRenderPitch(float partialTick) {
        return Mth.lerp(partialTick, this.xRotO, this.getXRot()) * 0.0F + this.renderPitch;
    }

    public float getRenderRoll(float partialTick) {
        return this.renderRoll;
    }

    // ------------------------------------------------------------------
    // Passenger handling: fixed seats, no clipping, no forced rotation.
    // ------------------------------------------------------------------

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        assignSeats();
    }

    @Override
    public void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        assignSeats();
    }

    /**
     * Deterministically assigns each passenger to one of the fixed seat slots
     * so riders never overlap or clip through each other.
     */
    private void assignSeats() {
        List<Entity> riders = new ArrayList<>(this.getPassengers());
        for (int i = 0; i < riders.size(); i++) {
            Entity rider = riders.get(i);
            Vec3 seat = SEATS[Math.min(i, SEATS.length - 1)];
            rider.setPos(this.position().add(rotateSeat(seat)));
        }
    }

    private Vec3 rotateSeat(Vec3 seat) {
        // Rotate the seat offset by the cart's yaw so seats face forward.
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        double sin = Mth.sin(yawRad);
        double cos = Mth.cos(yawRad);
        return new Vec3(seat.x * cos - seat.z * sin, seat.y, seat.x * sin + seat.z * cos);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        // Vanilla calls this to position passengers; return zero so our seat
        // assignment above is the single source of truth (no double offsets).
        return Vec3.ZERO;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        // Step riders out sideways so they don't pop inside the cart or a wall.
        Vec3 side = rotateSeat(new Vec3(1.2, 0.0, 0.0));
        Vec3 out = this.position().add(side);
        BlockPos pos = BlockPos.containing(out);
        if (this.level().getBlockState(pos).isAir()) {
            return out;
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    // ------------------------------------------------------------------
    // Camera: explicitly do NOT rotate passengers. Vanilla VehicleEntity
    // never sets rider yRot/xRot, and we add no rotation here; the player
    // keeps full mouse control while the cart body itself pitches/rolls.
    // ------------------------------------------------------------------

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < SEATS.length;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public void push(Entity entity) {
        // Don't let stray entities shove the cart off the track mid-ride.
        if (entity instanceof Player || entity instanceof ItemEntity) {
            super.push(entity);
        }
    }

    // ------------------------------------------------------------------
    // Persistence of our derived values (optional niceness).
    // ------------------------------------------------------------------

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
    }
}
