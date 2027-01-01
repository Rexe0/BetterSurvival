package me.rexe0.bettersurvival.mobs;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import me.rexe0.bettersurvival.util.EntityDataUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.feature.EndSpikeFeature;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EnderDragonChangePhaseEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.util.*;

public class CustomDragon extends EnderDragon {

    private enum Attack { NONE, DIVE, BARRAGE, BEAM }
    private static final class Beam {
        private final ServerPlayer player;
        private final EndCrystal crystal;
        private Vec3 anchor;

        private Beam(ServerPlayer player, EndCrystal crystal) {
            this.player = player;
            this.crystal = crystal;
            this.anchor = player.position();
        }
    }

    private static final double TARGET_RANGE = 150;
    private static final double DIVE_SPEED = 1.4;
    private static final double DIVE_LENGTH = 45;
    private static final double DIVE_HEIGHT = 25;
    private static final double DIVE_CLEARANCE = 3;
    private static final int BARRAGE_SHOTS = 4;
    private static final int BARRAGE_WINDUP = 10;
    private static final int BEAM_CHARGE = 70;
    private static final int BEAM_DELAY = 20;
    private static final int PERCH_DELAY = 600;
    private static final int ENDERMEN_INTERVAL = 2400;
    private static final Set<Block> FIRES = new HashSet<>();

    private Attack attack = Attack.NONE;
    private ServerPlayer target;
    private int age;
    private int cooldown = 200;

    private Vec3 heading;
    private Vec3 anchor;
    private double progress;
    private boolean swooping;
    private final List<Beam> beams = new ArrayList<>();
    private EndCrystal perchCrystal;
    private int perchTimer = PERCH_DELAY;
    private boolean perching;
    private int endermenTimer = ENDERMEN_INTERVAL;

    public CustomDragon(ServerLevel level) {
        super(EntityTypes.ENDER_DRAGON, level);
        getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
    }

    public static CustomDragon spawn(ServerLevel level, double x, double y, double z) {
        CustomDragon dragon = new CustomDragon(level);
        dragon.snapTo(x, y, z, 0, 0);
        level.addFreshEntity(dragon, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return dragon;
    }

    @Override
    public void aiStep() {
        if (level() instanceof ServerLevel level) {
            org.bukkit.entity.EnderDragon bukkitDragon = (org.bukkit.entity.EnderDragon) getBukkitEntity();
            if (EnderDragonChanges.inSecondPhase(bukkitDragon)) {
                tickPerch(level);
                tickAttack(level);
            } else if (isAlive() && --endermenTimer <= 0) {
                endermenAttack(bukkitDragon);
                endermenTimer = ENDERMEN_INTERVAL;
            }
        }
        super.aiStep();
        if (nearestCrystal != null && (nearestCrystal == perchCrystal
                || beams.stream().anyMatch(beam -> beam.crystal == nearestCrystal))) {
            nearestCrystal = null;
        }
    }

    private void endermenAttack(org.bukkit.entity.EnderDragon dragon) {
        int duration = switch (dragon.getWorld().getDifficulty()) {
            default -> 0;
            case NORMAL -> 200;
            case HARD -> 400;
        };

        if (duration == 0) return;

        int amount = switch (dragon.getWorld().getDifficulty()) {
            default -> 0;
            case NORMAL -> 2;
            case HARD -> 4;
        };

        for (Player player : getPlayersInRange(dragon)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, duration, 0, true));
            player.playSound(player.getLocation(), Sound.ENTITY_WARDEN_ROAR, 2, 0);

            int i = amount;
            for (Enderman enderman : player.getWorld().getEntitiesByClass(Enderman.class)) {
                if (enderman.getLocation().distanceSquared(player.getLocation()) > 40000) continue;
                if (enderman.getScoreboardTags().contains("enderAggro")) continue;
                enderman.setTarget(player);
                enderman.addScoreboardTag("enderAggro");

                List<SynchedEntityData.DataValue<?>> eData = new ArrayList<>();
                eData.add(SynchedEntityData.DataValue.create(new EntityDataAccessor<>(0, EntityDataSerializers.BYTE), (byte)0x40));
                ClientboundSetEntityDataPacket packet = new ClientboundSetEntityDataPacket(enderman.getEntityId(), eData);

                ((CraftPlayer) player).getHandle().connection.send(packet);
                i--;
                if (i <= 0) break;
            }
        }
    }

    private List<org.bukkit.entity.Player> getPlayersInRange(org.bukkit.entity.EnderDragon dragon) {
        return dragon.getWorld().getPlayers().stream()
                .filter(p -> p.getLocation().distanceSquared(dragon.getLocation()) < 40000)
                .toList();
    }

    private void tickPerch(ServerLevel level) {
        var current = getPhaseManager().getCurrentPhase();
        if (!isAlive() || current.getPhase() == EnderDragonPhase.DYING) {
            if (perchCrystal != null) perchCrystal.discard();
            perchCrystal = null;
            return;
        }
        if (perching) {
            if (isCruising()) {
                perching = false;
                perchTimer = PERCH_DELAY;

                getBukkitEntity().getAttribute(Attribute.ARMOR).setBaseValue(20);
                getBukkitEntity().getAttribute(Attribute.ARMOR_TOUGHNESS).setBaseValue(5);
            }
            return;
        }
        if (current.isSitting()) {
            perching = true;
            return;
        }
        if (perchCrystal != null) {
            if (!perchCrystal.isRemoved()) return;
            boolean destroyed = perchCrystal.getRemovalReason() == net.minecraft.world.entity.Entity.RemovalReason.KILLED;
            perchCrystal = null;
            if (destroyed) {
                if (attack != Attack.NONE) endAttack();
                perching = true;
                getPhaseManager().setPhase(EnderDragonPhase.LANDING_APPROACH);
                resetSittingDamage();
                getBukkitEntity().getAttribute(Attribute.ARMOR).setBaseValue(10);
                getBukkitEntity().getAttribute(Attribute.ARMOR_TOUGHNESS).setBaseValue(0);
            }
        } else if (perchTimer > 0) {
            perchTimer--;
        } else if (!level.players().isEmpty()) {
            spawnPerchCrystal(level);
        }
    }

    private void resetSittingDamage() {
        try {
            Field field = EnderDragon.class.getDeclaredField("sittingDamageReceived");
            field.setAccessible(true);
            field.setFloat(this, 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot reset the dragon's perch damage", e);
        }
    }
    private void spawnPerchCrystal(ServerLevel level) {
        var spikes = EndSpikeFeature.getSpikesForLevel(level);
        var empty = spikes.stream()
                .filter(s -> level.getEntitiesOfClass(EndCrystal.class, s.getTopBoundingBox()).isEmpty())
                .toList();
        var choices = empty.isEmpty() ? spikes : empty;
        var spike = choices.get(random.nextInt(choices.size()));

        double x = spike.getCenterX() + 0.5;
        double y = spike.getHeight() + 1;
        double z = spike.getCenterZ() + 0.5;
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.isLoaded(pos)) return;

        level.getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()).forEach(EndCrystal::discard);
        perchCrystal = new EndCrystal(level, x, y, z);
        perchCrystal.persist = false;
        perchCrystal.setBeamTarget(pos.above(100));
        level.addFreshEntity(perchCrystal);
        level.getWorld().strikeLightningEffect(new Location(level.getWorld(), x, y, z));
    }

    private void tickAttack(ServerLevel level) {
        if (!isAlive() || getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
            if (attack != Attack.NONE) endAttack();
            return;
        }
        if (attack == Attack.NONE) {
            if (isCruising() && --cooldown <= 0) chooseAttack(level);
            return;
        }
        if (attack != Attack.BEAM && !isValidTarget(level, target)) {
            endAttack();
            return;
        }
        switch (attack) {
            case DIVE -> tickDive(level);
            case BARRAGE -> tickBarrage(level);
            case BEAM -> tickBeam(level);
            default -> { }
        }
        age++;
    }
    private boolean isValidTarget(ServerLevel level, ServerPlayer player) {
        return !player.hasDisconnected() && player.isAlive() && player.level() == level;
    }

    private boolean isCruising() {
        var phase = getPhaseManager().getCurrentPhase().getPhase();
        return phase == EnderDragonPhase.HOLDING_PATTERN
                || phase == EnderDragonPhase.STRAFE_PLAYER
                || phase == EnderDragonPhase.CHARGING_PLAYER;
    }

    private void chooseAttack(ServerLevel level) {
        List<ServerPlayer> players = level.players().stream()
                .filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator())
                .filter(p -> p.distanceToSqr(this) < TARGET_RANGE * TARGET_RANGE)
                .toList();
        if (players.isEmpty()) return;

        target = players.get(random.nextInt(players.size()));
        attack = Attack.values()[1 + random.nextInt(3)];
        age = 0;

        if (attack == Attack.DIVE) {
            aimDive();
            swooping = false;
            progress = -1;
            getPhaseManager().setPhase(EnderDragonPhase.HOVERING);
        } else if (attack == Attack.BARRAGE) {
            anchor = target.position();
        } else {
            for (ServerPlayer player : players) {
                beams.add(new Beam(player, createBeamCrystal(level)));
            }
        }
    }

    private void endAttack() {
        if (attack == Attack.DIVE && getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.HOVERING) {
            getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        }
        beams.forEach(beam -> beam.crystal.discard());
        beams.clear();
        attack = Attack.NONE;
        target = null;
        cooldown = 160 + random.nextInt(120);
    }

    private void aimDive() {
        Vec3 flat = target.position().subtract(position()).multiply(1, 0, 1);
        heading = flat.lengthSqr() < 1 ? new Vec3(1, 0, 0) : flat.normalize();
        anchor = target.position().add(0, DIVE_CLEARANCE, 0);
    }

    private Vec3 divePoint(double t) {
        return anchor.add(heading.scale(t * DIVE_LENGTH)).add(0, DIVE_HEIGHT * t * t, 0);
    }

    private void tickDive(ServerLevel level) {
        if (age > 300 || getPhaseManager().getCurrentPhase().getPhase() != EnderDragonPhase.HOVERING) {
            endAttack();
            return;
        }
        Vec3 next;
        if (swooping) {
            progress += DIVE_SPEED / DIVE_LENGTH;
            if (progress > 1) {
                endAttack();
                return;
            }
            next = divePoint(progress);
        } else {
            Vec3 step = divePoint(-1).subtract(position());
            if (step.length() <= DIVE_SPEED) {
                swooping = true;
                aimDive();
                play(level, position(), SoundEvents.ENDER_DRAGON_GROWL, 8, 1);
                next = divePoint(-1);
            } else {
                next = position().add(step.normalize().scale(DIVE_SPEED));
            }
        }

        // The dragon faces (sin yaw, -cos yaw).
        setYRot((float) Math.toDegrees(Math.atan2(heading.x, -heading.z)));
        setPos(next);
        setDeltaMovement(Vec3.ZERO);

        if (swooping && Math.abs(progress) < 0.55) breathe(level);
    }

    private void breathe(ServerLevel level) {
        Vec3 mouth = head.position().add(heading);
        for (int i = 0; i < 40; i++) {
            level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 0,
                    heading.x * 0.6 + random.nextDouble() * 0.6 - 0.3,
                    -0.8,
                    heading.z * 0.6 + random.nextDouble() * 0.6 - 0.3,
                    0.7);
        }
        if (age % 4 == 0)
            play(level, mouth, SoundEvents.FIRECHARGE_USE, 4, 0.6F);

        Vec3 below = position().add(heading.scale(5));
        ignite(level, below, 3, 20);

        for (ServerPlayer player : level.players()) {
            double dx = player.getX() - below.x;
            double dy = below.y - player.getY();
            double dz = player.getZ() - below.z;
            if (dx * dx + dz * dz <= 16 && dy >= -1 && dy <= 12
                    && player.hurtServer(level, damageSources().mobAttack(this), 4)) {
                player.igniteForSeconds(4);
            }
        }
    }

    private void tickBarrage(ServerLevel level) {
        if (age < BARRAGE_WINDUP) return;
        if (age == BARRAGE_WINDUP) {
            Vec3 moved = target.position().subtract(anchor).multiply(1, 0, 1);
            Vec3 facing = Vec3.directionFromRotation(0, target.getYRot());
            heading = moved.lengthSqr() > 0.04 ? moved.normalize() : facing;
            anchor = target.position();
        }
        int elapsed = age - BARRAGE_WINDUP;
        if (elapsed % 4 != 0) return;

        int shot = elapsed / 4;
        BlockPos ground = surface(level, anchor.add(heading.scale(shot * 8)).add(0, 8, 0), 32);
        if (ground != null) {
            Vec3 mouth = head.position().add(0, -1, 0);
            Vec3 direction = Vec3.atBottomCenterOf(ground).subtract(mouth).normalize();
            DragonFireball fireball = new DragonFireball(level, this, direction);
            fireball.snapTo(mouth.x, mouth.y, mouth.z, 0, 0);
            fireball.setDeltaMovement(direction.scale(1.2));
            level.addFreshEntity(fireball);
            play(level, mouth, SoundEvents.ENDER_DRAGON_SHOOT, 6, 1);
        }
        if (shot + 1 >= BARRAGE_SHOTS) endAttack();
    }

    private EndCrystal createBeamCrystal(ServerLevel level) {
        EndCrystal crystal = new EndCrystal(level, getX(), getY(), getZ()) {
            @Override
            public void tick() {
                if (!isPassenger()) discard();
            }
        };
        crystal.setShowBottom(false);
        crystal.persist = false;
        level.addFreshEntity(crystal);
        crystal.startRiding(this, true, true);
        return crystal;
    }

    private void tickBeam(ServerLevel level) {
        beams.removeIf(beam -> {
            if (isValidTarget(level, beam.player) && beam.crystal.getVehicle() == this) return false;
            beam.crystal.discard();
            return true;
        });
        if (beams.isEmpty()) {
            endAttack();
            return;
        }

        for (Beam beam : beams) {
            if (age < BEAM_CHARGE) {
                if (age == 0)
                    play(level, beam.anchor, SoundEvents.BEACON_ACTIVATE, 2, 0.9f);
                beam.anchor = beam.player.position();
            } else if (age == BEAM_CHARGE) {
                play(level, beam.anchor, SoundEvents.BEACON_DEACTIVATE, 4, 1.6F);
            }
            Vec3 anchor = beam.anchor;
            beam.crystal.setBeamTarget(BlockPos.containing(anchor).below());
            level.sendParticles(ParticleTypes.END_ROD, anchor.x, anchor.y, anchor.z,
                    age < BEAM_CHARGE ? 3 : 20, 1, 0.2, 1, 0.01);
        }

        if (age >= BEAM_CHARGE + BEAM_DELAY) {
            for (Beam beam : beams) {
                Vec3 anchor = beam.anchor;
                level.explode(this, anchor.x, anchor.y, anchor.z, 4, false, Level.ExplosionInteraction.NONE);
                ignite(level, anchor.add(0, 3, 0), 3, 8);
            }
            endAttack();
        }
    }

    private static BlockPos surface(ServerLevel level, Vec3 from, int depth) {
        BlockPos pos = BlockPos.containing(from);
        for (int i = 0; i < depth; i++, pos = pos.below()) {
            BlockPos below = pos.below();
            if (level.getBlockState(pos).isAir()
                    && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                return pos;
            }
        }
        return null;
    }

    private void ignite(ServerLevel level, Vec3 center, int radius, int depth) {
        FIRES.removeIf(block -> block.getType() != org.bukkit.Material.FIRE);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;
                BlockPos pos = surface(level, center.add(x, 0, z), depth);
                // Fire on bedrock in the End never burns out.
                if (pos == null || level.getBlockState(pos.below()).is(Blocks.BEDROCK)) continue;
                level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
                FIRES.add(CraftBlock.at(level, pos));
            }
        }
    }

    private static void play(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, pitch);
    }

    public static void register(Plugin plugin) {
        Hooks hooks = new Hooks(plugin);
        Bukkit.getPluginManager().registerEvents(hooks, plugin);
        for (World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(org.bukkit.entity.EnderDragon.class).forEach(hooks::queueReplacement);
        }
    }

    private static void replace(EnderDragon old) {
        if (!(old.level() instanceof ServerLevel level) || old.isRemoved() || !old.isAlive()) return;
        EnderDragonFight fight = level.getDragonFight();
        var phase = old.getPhaseManager().getCurrentPhase().getPhase();
        if (fight == null || phase == EnderDragonPhase.DYING) return;

        CustomDragon dragon = new CustomDragon(level);
        dragon.snapTo(old.getX(), old.getY(), old.getZ(), old.getYRot(), old.getXRot());
        dragon.setFightOrigin(old.getFightOrigin());
        dragon.setHealth(old.getHealth());
        dragon.setCustomName(old.getCustomName());
        dragon.getPhaseManager().setPhase(phase);
        org.bukkit.entity.EnderDragon bukkitDrag = (org.bukkit.entity.EnderDragon) dragon.getBukkitEntity();
        org.bukkit.entity.EnderDragon oldBukkitDrag = (org.bukkit.entity.EnderDragon) old.getBukkitEntity();
        bukkitDrag.getAttribute(Attribute.ARMOR).setBaseValue(oldBukkitDrag.getAttribute(Attribute.ARMOR).getBaseValue());
        bukkitDrag.getAttribute(Attribute.ARMOR_TOUGHNESS).setBaseValue(oldBukkitDrag.getAttribute(Attribute.ARMOR_TOUGHNESS).getBaseValue());
        EntityDataUtil.setIntegerValue(bukkitDrag, "dragonPhase", EntityDataUtil.getIntegerValue(oldBukkitDrag, "dragonPhase"));

        boolean fightDragon = old.getUUID().equals(fight.dragonUUID());
        if (fightDragon) dragon.setDragonFight(fight);
        if (!level.addFreshEntity(dragon, CreatureSpawnEvent.SpawnReason.CUSTOM)) return;
        if (fightDragon) {
            setFightDragon(fight, dragon.getUUID());
            fight.updateDragon(dragon);
        }
        old.discard();
    }

    private static void setFightDragon(EnderDragonFight fight, UUID id) {
        try {
            Field field = EnderDragonFight.class.getDeclaredField("dragonUUID");
            field.setAccessible(true);
            field.set(fight, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot link the dragon to the End fight", e);
        }
    }

    private static final class Hooks implements Listener {
        private final Plugin plugin;

        private Hooks(Plugin plugin) {
            this.plugin = plugin;
        }

        private void queueReplacement(org.bukkit.entity.Entity entity) {
            if (entity instanceof CraftEntity craft
                    && craft.getHandle() instanceof EnderDragon dragon
                    && !(dragon instanceof CustomDragon)) {
                // The fight records the original dragon's UUID after adding it to the world.
                Bukkit.getScheduler().runTask(plugin, () -> replace(dragon));
            }
        }

        @EventHandler
        public void onAdd(EntityAddToWorldEvent event) {
            queueReplacement(event.getEntity());
        }

        @EventHandler
        public void onPhaseChange(EnderDragonChangePhaseEvent event) {
            var next = event.getNewPhase();
            if (event.getEntity() instanceof CraftEntity entity
                    && entity.getHandle() instanceof CustomDragon dragon
                    && EnderDragonChanges.inSecondPhase((org.bukkit.entity.EnderDragon) entity)
                    && !dragon.perching
                    && (next == org.bukkit.entity.EnderDragon.Phase.FLY_TO_PORTAL
                    || next == org.bukkit.entity.EnderDragon.Phase.LAND_ON_PORTAL)) {
                event.setNewPhase(org.bukkit.entity.EnderDragon.Phase.CIRCLING);
            }
        }

        @EventHandler
        public void onCrystalDamage(EntityDamageEvent event) {
            if (event.getEntity() instanceof CraftEntity entity
                    && entity.getHandle() instanceof EndCrystal crystal
                    && crystal.getVehicle() instanceof CustomDragon) {
                event.setCancelled(true);
            }
        }

        @EventHandler
        public void onBreak(EntityExplodeEvent event) {
            if (event.getEntity() instanceof CraftEntity entity
                    && entity.getHandle() instanceof CustomDragon dragon
                    && dragon.attack == Attack.DIVE) {
                event.blockList().clear();
            }
        }

        @EventHandler
        public void onSpread(BlockSpreadEvent event) {
            if (FIRES.contains(event.getSource())) event.setCancelled(true);
        }

        @EventHandler
        public void onBurn(BlockBurnEvent event) {
            if (FIRES.contains(event.getIgnitingBlock())) event.setCancelled(true);
        }
    }
}