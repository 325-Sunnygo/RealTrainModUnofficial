package com.portofino.realtrainmodunofficial.script.legacy;

/** SRG 名 → 1.21.1 の同じ処理。自動生成。手で直す物は Legacy*Members に書く (そちらが優先)。 */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedCommon2 {
    private GeneratedCommon2() {
    }

    public static final class world_entity_animal_TropicalFish {
        public static void func_70037_a(net.minecraft.world.entity.animal.TropicalFish o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
    }

    public static final class world_entity_animal_Turtle {
        public static void func_70037_a(net.minecraft.world.entity.animal.Turtle o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Turtle o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Turtle o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.animal.Turtle o) throws Throwable {return o.getAmbientSoundInterval();}
        public static boolean func_96092_aw(net.minecraft.world.entity.animal.Turtle o) throws Throwable {return o.isPushedByFluid();}
    }

    public static final class world_entity_animal_WaterAnimal {
        public static int func_70627_aG(net.minecraft.world.entity.animal.WaterAnimal o) throws Throwable {return o.getAmbientSoundInterval();}
        public static void func_70030_z(net.minecraft.world.entity.animal.WaterAnimal o) throws Throwable {o.baseTick();}
        public static boolean func_96092_aw(net.minecraft.world.entity.animal.WaterAnimal o) throws Throwable {return o.isPushedByFluid();}
    }

    public static final class world_entity_animal_Wolf {
        public static void func_70103_a(net.minecraft.world.entity.animal.Wolf o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70645_a(net.minecraft.world.entity.animal.Wolf o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.animal.Wolf o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static boolean func_142018_a(net.minecraft.world.entity.animal.Wolf o, net.minecraft.world.entity.LivingEntity a0, net.minecraft.world.entity.LivingEntity a1) throws Throwable {return o.wantsToAttack(a0, a1);}
        public static boolean func_70878_b(net.minecraft.world.entity.animal.Wolf o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Wolf o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static float func_70923_f(net.minecraft.world.entity.animal.Wolf o, float a0, float a1) throws Throwable {return o.getBodyRollAngle(a0, a1);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Wolf o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.animal.Wolf o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Wolf o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static void func_70918_i(net.minecraft.world.entity.animal.Wolf o, boolean a0) throws Throwable {o.setIsInterested(a0);}
        public static float func_70915_j(net.minecraft.world.entity.animal.Wolf o, float a0) throws Throwable {return o.getWetShade(a0);}
        public static float func_70917_k(net.minecraft.world.entity.animal.Wolf o, float a0) throws Throwable {return o.getHeadRollAngle(a0);}
        public static int func_70646_bf(net.minecraft.world.entity.animal.Wolf o) throws Throwable {return o.getMaxHeadXRot();}
        public static int func_70641_bl(net.minecraft.world.entity.animal.Wolf o) throws Throwable {return o.getMaxSpawnClusterSize();}
        public static boolean func_70921_u(net.minecraft.world.entity.animal.Wolf o) throws Throwable {return o.isWet();}
        public static float func_70920_v(net.minecraft.world.entity.animal.Wolf o) throws Throwable {return o.getTailAngle();}
        public static net.minecraft.world.item.DyeColor func_175546_cu(net.minecraft.world.entity.animal.Wolf o) throws Throwable {return o.getCollarColor();}
        public static boolean func_70922_bv(net.minecraft.world.entity.animal.Wolf o) throws Throwable {return o.isInterested();}
    }

    public static final class world_entity_animal_horse_AbstractChestedHorse {
        public static void func_70037_a(net.minecraft.world.entity.animal.horse.AbstractChestedHorse o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_110207_m(net.minecraft.world.entity.animal.horse.AbstractChestedHorse o, boolean a0) throws Throwable {o.setChest(a0);}
        public static boolean func_190695_dh(net.minecraft.world.entity.animal.horse.AbstractChestedHorse o) throws Throwable {return o.hasChest();}
        public static int func_190696_dl(net.minecraft.world.entity.animal.horse.AbstractChestedHorse o) throws Throwable {return o.getInventoryColumns();}
    }

    public static final class world_entity_animal_horse_AbstractHorse {
        public static int field_110278_bp(net.minecraft.world.entity.animal.horse.AbstractHorse o) {return o.tailCounter;}
        public static void field_110278_bp(net.minecraft.world.entity.animal.horse.AbstractHorse o, int v) {o.tailCounter = v;}
        public static int field_110279_bq(net.minecraft.world.entity.animal.horse.AbstractHorse o) {return o.sprintCounter;}
        public static void field_110279_bq(net.minecraft.world.entity.animal.horse.AbstractHorse o, int v) {o.sprintCounter = v;}
        public static void func_70103_a(net.minecraft.world.entity.animal.horse.AbstractHorse o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_76316_a(net.minecraft.world.entity.animal.horse.AbstractHorse o, net.minecraft.world.Container a0) throws Throwable {o.containerChanged(a0);}
        public static boolean func_70878_b(net.minecraft.world.entity.animal.horse.AbstractHorse o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.horse.AbstractHorse o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184775_b(net.minecraft.world.entity.animal.horse.AbstractHorse o, int a0) throws Throwable {o.handleStartJump(a0);}
        public static void func_184779_b(net.minecraft.world.entity.animal.horse.AbstractHorse o, java.util.UUID a0) throws Throwable {o.setOwnerUUID(a0);}
        public static void func_184777_r_(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {o.handleStopJump();}
        public static boolean func_110263_g(net.minecraft.world.entity.animal.horse.AbstractHorse o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.tameWithName(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.horse.AbstractHorse o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static void func_110238_s(net.minecraft.world.entity.animal.horse.AbstractHorse o, int a0) throws Throwable {o.setTemper(a0);}
        public static void func_110234_j(net.minecraft.world.entity.animal.horse.AbstractHorse o, boolean a0) throws Throwable {o.setTamed(a0);}
        public static int func_110198_t(net.minecraft.world.entity.animal.horse.AbstractHorse o, int a0) throws Throwable {return o.modifyTemper(a0);}
        public static void func_110255_k(net.minecraft.world.entity.animal.horse.AbstractHorse o, boolean a0) throws Throwable {o.setIsJumping(a0);}
        public static void func_110242_l(net.minecraft.world.entity.animal.horse.AbstractHorse o, boolean a0) throws Throwable {o.setBred(a0);}
        public static void func_110227_p(net.minecraft.world.entity.animal.horse.AbstractHorse o, boolean a0) throws Throwable {o.setEating(a0);}
        public static float func_110258_o(net.minecraft.world.entity.animal.horse.AbstractHorse o, float a0) throws Throwable {return o.getEatAnim(a0);}
        public static void func_110219_q(net.minecraft.world.entity.animal.horse.AbstractHorse o, boolean a0) throws Throwable {o.setStanding(a0);}
        public static float func_110223_p(net.minecraft.world.entity.animal.horse.AbstractHorse o, float a0) throws Throwable {return o.getStandAnim(a0);}
        public static float func_110201_q(net.minecraft.world.entity.animal.horse.AbstractHorse o, float a0) throws Throwable {return o.getMouthAnim(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getAmbientSoundInterval();}
        public static boolean func_70104_M(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isPushable();}
        public static void func_110206_u(net.minecraft.world.entity.animal.horse.AbstractHorse o, int a0) throws Throwable {o.onPlayerJump(a0);}
        public static net.minecraft.world.entity.LivingEntity func_184179_bs(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getControllingPassenger();}
        public static boolean func_70617_f_(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.onClimbable();}
        public static boolean func_70610_aX(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isImmobile();}
        public static int func_70641_bl(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getMaxSpawnClusterSize();}
        public static int func_190686_di(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getInventorySize();}
        public static boolean func_110248_bS(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isTamed();}
        public static java.util.UUID func_184780_dh(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getOwnerUUID();}
        public static boolean func_110246_bZ(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isJumping();}
        public static boolean func_110204_cc(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isEating();}
        public static boolean func_110209_cd(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isStanding();}
        public static boolean func_110205_ce(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isBred();}
        public static int func_110252_cg(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getTemper();}
        public static int func_190676_dC(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.getMaxTemper();}
        public static boolean func_190684_dE(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.canEatGrass();}
        public static void func_190687_dF(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {o.makeMad();}
        public static boolean func_110257_ck(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.isSaddled();}
        public static boolean func_184776_b(net.minecraft.world.entity.animal.horse.AbstractHorse o) throws Throwable {return o.canJump();}
    }

    public static final class world_entity_animal_horse_Donkey {
        public static boolean func_70878_b(net.minecraft.world.entity.animal.horse.Donkey o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
    }

    public static final class world_entity_animal_horse_Horse {
        public static void func_76316_a(net.minecraft.world.entity.animal.horse.Horse o, net.minecraft.world.Container a0) throws Throwable {o.containerChanged(a0);}
        public static boolean func_70878_b(net.minecraft.world.entity.animal.horse.Horse o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.horse.Horse o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
    }

    public static final class world_entity_animal_horse_Horse_HorseGroupData {
        public static net.minecraft.world.entity.animal.horse.Variant field_190885_a(net.minecraft.world.entity.animal.horse.Horse.HorseGroupData o) {return o.variant;}
    }

    public static final class world_entity_animal_horse_Llama {
        public static void func_82196_d(net.minecraft.world.entity.animal.horse.Llama o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static boolean func_70878_b(net.minecraft.world.entity.animal.horse.Llama o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_190715_a(net.minecraft.world.entity.animal.horse.Llama o, net.minecraft.world.entity.animal.horse.Llama a0) throws Throwable {o.joinCaravan(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.horse.Llama o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.horse.Llama o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static boolean func_70610_aX(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.isImmobile();}
        public static int func_190696_dl(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.getInventoryColumns();}
        public static int func_190676_dC(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.getMaxTemper();}
        public static boolean func_190684_dE(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.canEatGrass();}
        public static int func_190707_dL(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.getStrength();}
        public static net.minecraft.world.entity.animal.horse.Llama.Variant func_190719_dM(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.getVariant();}
        public static net.minecraft.world.item.DyeColor func_190704_dO(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.getSwag();}
        public static void func_190709_dP(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {o.leaveCaravan();}
        public static boolean func_190712_dQ(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.hasCaravanTail();}
        public static boolean func_190718_dR(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.inCaravan();}
        public static net.minecraft.world.entity.animal.horse.Llama func_190716_dS(net.minecraft.world.entity.animal.horse.Llama o) throws Throwable {return o.getCaravanHead();}
    }

    public static final class world_entity_animal_horse_SkeletonHorse {
        public static void func_70037_a(net.minecraft.world.entity.animal.horse.SkeletonHorse o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.horse.SkeletonHorse o) throws Throwable {o.aiStep();}
        public static void func_190691_p(net.minecraft.world.entity.animal.horse.SkeletonHorse o, boolean a0) throws Throwable {o.setTrap(a0);}
        public static boolean func_190690_dh(net.minecraft.world.entity.animal.horse.SkeletonHorse o) throws Throwable {return o.isTrap();}
    }

    public static final class world_entity_animal_horse_TraderLlama {
        public static void func_70037_a(net.minecraft.world.entity.animal.horse.TraderLlama o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.horse.TraderLlama o) throws Throwable {o.aiStep();}
    }

    public static final class world_entity_boss_EnderDragonPart {
        public static boolean func_70097_a(net.minecraft.world.entity.boss.EnderDragonPart o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static boolean func_70028_i(net.minecraft.world.entity.boss.EnderDragonPart o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.is(a0);}
        public static boolean func_70067_L(net.minecraft.world.entity.boss.EnderDragonPart o) throws Throwable {return o.isPickable();}
    }

    public static final class world_entity_boss_enderdragon_EndCrystal {
        public static int field_70261_a(net.minecraft.world.entity.boss.enderdragon.EndCrystal o) {return o.time;}
        public static void field_70261_a(net.minecraft.world.entity.boss.enderdragon.EndCrystal o, int v) {o.time = v;}
        public static boolean func_70112_a(net.minecraft.world.entity.boss.enderdragon.EndCrystal o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.boss.enderdragon.EndCrystal o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_184516_a(net.minecraft.world.entity.boss.enderdragon.EndCrystal o, net.minecraft.core.BlockPos a0) throws Throwable {o.setBeamTarget(a0);}
        public static void func_184517_a(net.minecraft.world.entity.boss.enderdragon.EndCrystal o, boolean a0) throws Throwable {o.setShowBottom(a0);}
        public static net.minecraft.core.BlockPos func_184518_j(net.minecraft.world.entity.boss.enderdragon.EndCrystal o) throws Throwable {return o.getBeamTarget();}
        public static boolean func_184520_k(net.minecraft.world.entity.boss.enderdragon.EndCrystal o) throws Throwable {return o.showsBottom();}
        public static void func_70071_h_(net.minecraft.world.entity.boss.enderdragon.EndCrystal o) throws Throwable {o.tick();}
        public static void func_174812_G(net.minecraft.world.entity.boss.enderdragon.EndCrystal o) throws Throwable {o.kill();}
        public static boolean func_70067_L(net.minecraft.world.entity.boss.enderdragon.EndCrystal o) throws Throwable {return o.isPickable();}
    }

    public static final class world_entity_boss_enderdragon_EnderDragon {
        public static double[][] field_70979_e(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.positions;}
        public static int field_70976_f(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.posPointer;}
        public static void field_70976_f(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, int v) {o.posPointer = v;}
        public static net.minecraft.world.entity.boss.EnderDragonPart field_70986_h(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.head;}
        public static float field_70991_bC(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.oFlapTime;}
        public static void field_70991_bC(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, float v) {o.oFlapTime = v;}
        public static float field_70988_bD(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.flapTime;}
        public static void field_70988_bD(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, float v) {o.flapTime = v;}
        public static boolean field_70994_bF(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.inWall;}
        public static void field_70994_bF(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, boolean v) {o.inWall = v;}
        public static int field_70995_bG(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.dragonDeathTime;}
        public static void field_70995_bG(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, int v) {o.dragonDeathTime = v;}
        public static net.minecraft.world.entity.boss.enderdragon.EndCrystal field_70992_bH(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) {return o.nearestCrystal;}
        public static void field_70992_bH(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, net.minecraft.world.entity.boss.enderdragon.EndCrystal v) {o.nearestCrystal = v;}
        public static double[] func_70974_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, int a0, float a1) throws Throwable {return o.getLatencyPos(a0, a1);}
        public static net.minecraft.world.level.pathfinder.Path func_184666_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, int a0, int a1, net.minecraft.world.level.pathfinder.Node a2) throws Throwable {return o.findPath(a0, a1, a2);}
        public static float func_184667_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, int a0, double[] a1, double[] a2) throws Throwable {return o.getHeadPartYOffset(a0, a1, a2);}
        public static boolean func_70097_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_184672_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, net.minecraft.world.entity.boss.enderdragon.EndCrystal a0, net.minecraft.core.BlockPos a1, net.minecraft.world.damagesource.DamageSource a2) throws Throwable {o.onCrystalDestroyed(a0, a1, a2);}
        public static void func_70037_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70636_d(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {o.aiStep();}
        public static int func_184663_l(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, double a0, double a1, double a2) throws Throwable {return o.findClosestNode(a0, a1, a2);}
        public static net.minecraft.world.phys.Vec3 func_184665_a(net.minecraft.world.entity.boss.enderdragon.EnderDragon o, float a0) throws Throwable {return o.getHeadLookVector(a0);}
        public static void func_174812_G(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {o.kill();}
        public static boolean func_70067_L(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {return o.isPickable();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {return o.getSoundSource();}
        public static void func_70623_bb(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {o.checkDespawn();}
        public static int func_184671_o(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {return o.findClosestNode();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager func_184670_cT(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {return o.getPhaseManager();}
        public static net.minecraft.world.level.dimension.end.EndDragonFight func_184664_cU(net.minecraft.world.entity.boss.enderdragon.EnderDragon o) throws Throwable {return o.getDragonFight();}
    }

    public static final class world_entity_boss_enderdragon_EnderDragon_S {
        public static net.minecraft.network.syncher.EntityDataAccessor field_184674_a() {return net.minecraft.world.entity.boss.enderdragon.EnderDragon.DATA_PHASE;}
    }

    public static final class world_entity_boss_enderdragon_phases_AbstractDragonPhaseInstance {
        public static boolean func_188654_a(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {return o.isSitting();}
        public static void func_188655_a(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o, net.minecraft.world.entity.boss.enderdragon.EndCrystal a0, net.minecraft.core.BlockPos a1, net.minecraft.world.damagesource.DamageSource a2, net.minecraft.world.entity.player.Player a3) throws Throwable {o.onCrystalDestroyed(a0, a1, a2, a3);}
        public static void func_188657_b(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {o.doClientTick();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {o.begin();}
        public static void func_188658_e(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {o.end();}
        public static float func_188651_f(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {return o.getFlySpeed();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {return o.getFlyTargetLocation();}
        public static float func_188653_h(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance o) throws Throwable {return o.getTurnSpeed();}
    }

    public static final class world_entity_boss_enderdragon_phases_AbstractDragonSittingPhase {
        public static boolean func_188654_a(net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonSittingPhase o) throws Throwable {return o.isSitting();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonChargePlayerPhase {
        public static void func_188668_a(net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase o, net.minecraft.world.phys.Vec3 a0) throws Throwable {o.setTarget(a0);}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase o) throws Throwable {o.begin();}
        public static float func_188651_f(net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase o) throws Throwable {return o.getFlySpeed();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonDeathPhase {
        public static void func_188657_b(net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase o) throws Throwable {o.doClientTick();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase o) throws Throwable {o.begin();}
        public static float func_188651_f(net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase o) throws Throwable {return o.getFlySpeed();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonHoldingPatternPhase {
        public static void func_188655_a(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase o, net.minecraft.world.entity.boss.enderdragon.EndCrystal a0, net.minecraft.core.BlockPos a1, net.minecraft.world.damagesource.DamageSource a2, net.minecraft.world.entity.player.Player a3) throws Throwable {o.onCrystalDestroyed(a0, a1, a2, a3);}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase o) throws Throwable {o.begin();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonHoverPhase {
        public static boolean func_188654_a(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase o) throws Throwable {return o.isSitting();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase o) throws Throwable {o.begin();}
        public static float func_188651_f(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase o) throws Throwable {return o.getFlySpeed();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonHoverPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonLandingApproachPhase {
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingApproachPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingApproachPhase o) throws Throwable {o.begin();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingApproachPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingApproachPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonLandingPhase {
        public static void func_188657_b(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {o.doClientTick();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {o.begin();}
        public static float func_188651_f(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {return o.getFlySpeed();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static float func_188653_h(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {return o.getTurnSpeed();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonPhaseInstance {
        public static boolean func_188654_a(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {return o.isSitting();}
        public static void func_188655_a(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o, net.minecraft.world.entity.boss.enderdragon.EndCrystal a0, net.minecraft.core.BlockPos a1, net.minecraft.world.damagesource.DamageSource a2, net.minecraft.world.entity.player.Player a3) throws Throwable {o.onCrystalDestroyed(a0, a1, a2, a3);}
        public static void func_188657_b(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {o.doClientTick();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {o.begin();}
        public static void func_188658_e(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {o.end();}
        public static float func_188651_f(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {return o.getFlySpeed();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {return o.getFlyTargetLocation();}
        public static float func_188653_h(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {return o.getTurnSpeed();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonSittingAttackingPhase {
        public static void func_188657_b(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingAttackingPhase o) throws Throwable {o.doClientTick();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingAttackingPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingAttackingPhase o) throws Throwable {o.begin();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingAttackingPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonSittingFlamingPhase {
        public static void func_188657_b(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase o) throws Throwable {o.doClientTick();}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase o) throws Throwable {o.begin();}
        public static void func_188658_e(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase o) throws Throwable {o.end();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase o) throws Throwable {return o.getPhase();}
        public static void func_188663_j(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase o) throws Throwable {o.resetFlameCount();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonSittingScanningPhase {
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingScanningPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingScanningPhase o) throws Throwable {o.begin();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingScanningPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonStrafePlayerPhase {
        public static void func_188686_a(net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setTarget(a0);}
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase o) throws Throwable {o.begin();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_DragonTakeoffPhase {
        public static void func_188659_c(net.minecraft.world.entity.boss.enderdragon.phases.DragonTakeoffPhase o) throws Throwable {o.doServerTick();}
        public static void func_188660_d(net.minecraft.world.entity.boss.enderdragon.phases.DragonTakeoffPhase o) throws Throwable {o.begin();}
        public static net.minecraft.world.phys.Vec3 func_188650_g(net.minecraft.world.entity.boss.enderdragon.phases.DragonTakeoffPhase o) throws Throwable {return o.getFlyTargetLocation();}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188652_i(net.minecraft.world.entity.boss.enderdragon.phases.DragonTakeoffPhase o) throws Throwable {return o.getPhase();}
    }

    public static final class world_entity_boss_enderdragon_phases_EnderDragonPhase {
        public static net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance func_188736_a(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase o, net.minecraft.world.entity.boss.enderdragon.EnderDragon a0) throws Throwable {return o.createInstance(a0);}
        public static int func_188740_b(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase o) throws Throwable {return o.getId();}
    }

    public static final class world_entity_boss_enderdragon_phases_EnderDragonPhase_S {
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188741_a() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.HOLDING_PATTERN;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188742_b() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.STRAFE_PLAYER;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188743_c() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.LANDING_APPROACH;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188744_d() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.LANDING;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188745_e() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.TAKEOFF;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188746_f() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.SITTING_FLAMING;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188747_g() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.SITTING_SCANNING;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188748_h() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.SITTING_ATTACKING;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188749_i() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.CHARGING_PLAYER;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188750_j() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.DYING;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase field_188751_k() {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.HOVERING;}
        public static net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase func_188738_a(int a0) throws Throwable {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.getById(a0);}
        public static int func_188739_c() throws Throwable {return net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.getCount();}
    }

    public static final class world_entity_boss_enderdragon_phases_EnderDragonPhaseManager {
        public static net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance func_188756_a(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager o) throws Throwable {return o.getCurrentPhase();}
        public static void func_188758_a(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager o, net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase a0) throws Throwable {o.setPhase(a0);}
        public static net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance func_188757_b(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager o, net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase a0) throws Throwable {return o.getPhase(a0);}
    }

    public static final class world_entity_boss_wither_WitherBoss {
        public static float func_82207_a(net.minecraft.world.entity.boss.wither.WitherBoss o, int a0) throws Throwable {return o.getHeadYRot(a0);}
        public static void func_82211_c(net.minecraft.world.entity.boss.wither.WitherBoss o, int a0, int a1) throws Throwable {o.setAlternativeTarget(a0, a1);}
        public static boolean func_70097_a(net.minecraft.world.entity.boss.wither.WitherBoss o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_82196_d(net.minecraft.world.entity.boss.wither.WitherBoss o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.boss.wither.WitherBoss o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static float func_82210_r(net.minecraft.world.entity.boss.wither.WitherBoss o, int a0) throws Throwable {return o.getHeadXRot(a0);}
        public static void func_184178_b(net.minecraft.world.entity.boss.wither.WitherBoss o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.startSeenByPlayer(a0);}
        public static void func_184203_c(net.minecraft.world.entity.boss.wither.WitherBoss o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.stopSeenByPlayer(a0);}
        public static boolean func_70687_e(net.minecraft.world.entity.boss.wither.WitherBoss o, net.minecraft.world.effect.MobEffectInstance a0) throws Throwable {return o.canBeAffected(a0);}
        public static void func_70636_d(net.minecraft.world.entity.boss.wither.WitherBoss o) throws Throwable {o.aiStep();}
        public static void func_82206_m(net.minecraft.world.entity.boss.wither.WitherBoss o) throws Throwable {o.makeInvulnerable();}
        public static void func_82215_s(net.minecraft.world.entity.boss.wither.WitherBoss o, int a0) throws Throwable {o.setInvulnerableTicks(a0);}
        public static int func_82203_t(net.minecraft.world.entity.boss.wither.WitherBoss o, int a0) throws Throwable {return o.getAlternativeTarget(a0);}
        public static void func_70623_bb(net.minecraft.world.entity.boss.wither.WitherBoss o) throws Throwable {o.checkDespawn();}
        public static int func_82212_n(net.minecraft.world.entity.boss.wither.WitherBoss o) throws Throwable {return o.getInvulnerableTicks();}
    }

    public static final class world_entity_boss_wither_WitherBoss_S {
        public static boolean func_181033_a(net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return net.minecraft.world.entity.boss.wither.WitherBoss.canDestroy(a0);}
    }

    public static final class world_entity_decoration_ArmorStand {
        public static long field_175437_i(net.minecraft.world.entity.decoration.ArmorStand o) {return o.lastHit;}
        public static void field_175437_i(net.minecraft.world.entity.decoration.ArmorStand o, long v) {o.lastHit = v;}
        public static void func_70103_a(net.minecraft.world.entity.decoration.ArmorStand o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70112_a(net.minecraft.world.entity.decoration.ArmorStand o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_184201_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.world.entity.EquipmentSlot a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItemSlot(a0, a1);}
        public static net.minecraft.world.InteractionResult func_184199_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.phys.Vec3 a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.interactAt(a0, a1, a2);}
        public static void func_175415_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.core.Rotations a0) throws Throwable {o.setHeadPose(a0);}
        public static void func_70037_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static net.minecraft.world.item.ItemStack func_184582_a(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.world.entity.EquipmentSlot a0) throws Throwable {return o.getItemBySlot(a0);}
        public static void func_175424_b(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.core.Rotations a0) throws Throwable {o.setBodyPose(a0);}
        public static void func_175405_c(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.core.Rotations a0) throws Throwable {o.setLeftArmPose(a0);}
        public static void func_175428_d(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.core.Rotations a0) throws Throwable {o.setRightArmPose(a0);}
        public static void func_175417_e(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.core.Rotations a0) throws Throwable {o.setLeftLegPose(a0);}
        public static void func_175427_f(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.core.Rotations a0) throws Throwable {o.setRightLegPose(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {o.tick();}
        public static void func_82142_c(net.minecraft.world.entity.decoration.ArmorStand o, boolean a0) throws Throwable {o.setInvisible(a0);}
        public static boolean func_175410_n(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isSmall();}
        public static void func_70034_d(net.minecraft.world.entity.decoration.ArmorStand o, float a0) throws Throwable {o.setYHeadRot(a0);}
        public static void func_181013_g(net.minecraft.world.entity.decoration.ArmorStand o, float a0) throws Throwable {o.setYBodyRot(a0);}
        public static boolean func_175402_q(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isShowArms();}
        public static boolean func_175414_r(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isNoBasePlate();}
        public static void func_175413_k(net.minecraft.world.entity.decoration.ArmorStand o, boolean a0) throws Throwable {o.setShowArms(a0);}
        public static boolean func_181026_s(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isMarker();}
        public static void func_175426_l(net.minecraft.world.entity.decoration.ArmorStand o, boolean a0) throws Throwable {o.setNoBasePlate(a0);}
        public static net.minecraft.core.Rotations func_175418_s(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getHeadPose();}
        public static net.minecraft.core.Rotations func_175408_t(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getBodyPose();}
        public static boolean func_85031_j(net.minecraft.world.entity.decoration.ArmorStand o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.skipAttackInteraction(a0);}
        public static net.minecraft.core.Rotations func_175404_u(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getLeftArmPose();}
        public static net.minecraft.core.Rotations func_175411_v(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getRightArmPose();}
        public static net.minecraft.core.Rotations func_175403_w(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getLeftLegPose();}
        public static net.minecraft.core.Rotations func_175407_x(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getRightLegPose();}
        public static void func_174812_G(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {o.kill();}
        public static boolean func_70067_L(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isPickable();}
        public static boolean func_70104_M(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isPushable();}
        public static java.lang.Iterable func_184214_aD(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getHandSlots();}
        public static java.lang.Iterable func_184193_aE(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getArmorSlots();}
        public static boolean func_70613_aW(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isEffectiveAi();}
        public static net.minecraft.world.entity.HumanoidArm func_184591_cq(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getMainArm();}
        public static boolean func_184603_cC(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isAffectedByPotions();}
        public static boolean func_190631_cK(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.attackable();}
        public static boolean func_70631_g_(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.isBaby();}
        public static net.minecraft.world.level.material.PushReaction func_184192_z(net.minecraft.world.entity.decoration.ArmorStand o) throws Throwable {return o.getPistonPushReaction();}
    }

    public static final class world_entity_decoration_ArmorStand_S {
        public static net.minecraft.network.syncher.EntityDataAccessor field_184801_a() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_CLIENT_FLAGS;}
        public static net.minecraft.network.syncher.EntityDataAccessor field_184802_b() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_HEAD_POSE;}
        public static net.minecraft.network.syncher.EntityDataAccessor field_184803_c() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_BODY_POSE;}
        public static net.minecraft.network.syncher.EntityDataAccessor field_184804_d() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_LEFT_ARM_POSE;}
        public static net.minecraft.network.syncher.EntityDataAccessor field_184805_e() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_RIGHT_ARM_POSE;}
        public static net.minecraft.network.syncher.EntityDataAccessor field_184806_f() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_LEFT_LEG_POSE;}
        public static net.minecraft.network.syncher.EntityDataAccessor field_184807_g() {return net.minecraft.world.entity.decoration.ArmorStand.DATA_RIGHT_LEG_POSE;}
    }

    public static final class world_entity_decoration_HangingEntity {
        public static net.minecraft.world.entity.item.ItemEntity func_70099_a(net.minecraft.world.entity.decoration.HangingEntity o, net.minecraft.world.item.ItemStack a0, float a1) throws Throwable {return o.spawnAtLocation(a0, a1);}
        public static float func_184217_a(net.minecraft.world.entity.decoration.HangingEntity o, net.minecraft.world.level.block.Mirror a0) throws Throwable {return o.mirror(a0);}
        public static float func_184229_a(net.minecraft.world.entity.decoration.HangingEntity o, net.minecraft.world.level.block.Rotation a0) throws Throwable {return o.rotate(a0);}
        public static boolean func_70518_d(net.minecraft.world.entity.decoration.HangingEntity o) throws Throwable {return o.survives();}
        public static void func_184523_o(net.minecraft.world.entity.decoration.HangingEntity o) throws Throwable {o.playPlacementSound();}
        public static net.minecraft.core.Direction func_174811_aO(net.minecraft.world.entity.decoration.HangingEntity o) throws Throwable {return o.getDirection();}
    }

    public static final class world_entity_decoration_ItemFrame {
        public static boolean func_70112_a(net.minecraft.world.entity.decoration.ItemFrame o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_82336_g(net.minecraft.world.entity.decoration.ItemFrame o, int a0) throws Throwable {o.setRotation(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_110128_b(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.world.entity.Entity a0) throws Throwable {o.dropItem(a0);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static void func_174864_a(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.world.item.ItemStack a0, boolean a1) throws Throwable {o.setItem(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_82334_a(net.minecraft.world.entity.decoration.ItemFrame o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.setItem(a0);}
        public static boolean func_70518_d(net.minecraft.world.entity.decoration.ItemFrame o) throws Throwable {return o.survives();}
        public static void func_70024_g(net.minecraft.world.entity.decoration.ItemFrame o, double a0, double a1, double a2) throws Throwable {o.push(a0, a1, a2);}
        public static void func_184523_o(net.minecraft.world.entity.decoration.ItemFrame o) throws Throwable {o.playPlacementSound();}
        public static net.minecraft.world.item.ItemStack func_82335_i(net.minecraft.world.entity.decoration.ItemFrame o) throws Throwable {return o.getItem();}
        public static int func_82333_j(net.minecraft.world.entity.decoration.ItemFrame o) throws Throwable {return o.getRotation();}
        public static int func_174866_q(net.minecraft.world.entity.decoration.ItemFrame o) throws Throwable {return o.getAnalogOutput();}
        public static void func_174812_G(net.minecraft.world.entity.decoration.ItemFrame o) throws Throwable {o.kill();}
    }

    public static final class world_entity_decoration_LeashFenceKnotEntity {
        public static boolean func_70112_a(net.minecraft.world.entity.decoration.LeashFenceKnotEntity o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_110128_b(net.minecraft.world.entity.decoration.LeashFenceKnotEntity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.dropItem(a0);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.decoration.LeashFenceKnotEntity o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.decoration.LeashFenceKnotEntity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static boolean func_70518_d(net.minecraft.world.entity.decoration.LeashFenceKnotEntity o) throws Throwable {return o.survives();}
        public static void func_184523_o(net.minecraft.world.entity.decoration.LeashFenceKnotEntity o) throws Throwable {o.playPlacementSound();}
    }

    public static final class world_entity_decoration_Painting {
        public static void func_110128_b(net.minecraft.world.entity.decoration.Painting o, net.minecraft.world.entity.Entity a0) throws Throwable {o.dropItem(a0);}
        public static void func_70037_a(net.minecraft.world.entity.decoration.Painting o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70012_b(net.minecraft.world.entity.decoration.Painting o, double a0, double a1, double a2, float a3, float a4) throws Throwable {o.moveTo(a0, a1, a2, a3, a4);}
        public static void func_184523_o(net.minecraft.world.entity.decoration.Painting o) throws Throwable {o.playPlacementSound();}
    }

    public static final class world_entity_item_FallingBlockEntity {
        public static int field_145812_b(net.minecraft.world.entity.item.FallingBlockEntity o) {return o.time;}
        public static void field_145812_b(net.minecraft.world.entity.item.FallingBlockEntity o, int v) {o.time = v;}
        public static boolean field_145813_c(net.minecraft.world.entity.item.FallingBlockEntity o) {return o.dropItem;}
        public static void field_145813_c(net.minecraft.world.entity.item.FallingBlockEntity o, boolean v) {o.dropItem = v;}
        public static net.minecraft.nbt.CompoundTag field_145810_d(net.minecraft.world.entity.item.FallingBlockEntity o) {return o.blockData;}
        public static void field_145810_d(net.minecraft.world.entity.item.FallingBlockEntity o, net.minecraft.nbt.CompoundTag v) {o.blockData = v;}
        public static void func_184530_a(net.minecraft.world.entity.item.FallingBlockEntity o, net.minecraft.core.BlockPos a0) throws Throwable {o.setStartPos(a0);}
        public static void func_85029_a(net.minecraft.world.entity.item.FallingBlockEntity o, net.minecraft.CrashReportCategory a0) throws Throwable {o.fillCrashReportCategory(a0);}
        public static net.minecraft.core.BlockPos func_184531_j(net.minecraft.world.entity.item.FallingBlockEntity o) throws Throwable {return o.getStartPos();}
        public static void func_70071_h_(net.minecraft.world.entity.item.FallingBlockEntity o) throws Throwable {o.tick();}
        public static boolean func_70067_L(net.minecraft.world.entity.item.FallingBlockEntity o) throws Throwable {return o.isPickable();}
        public static boolean func_70075_an(net.minecraft.world.entity.item.FallingBlockEntity o) throws Throwable {return o.isAttackable();}
        public static boolean func_90999_ad(net.minecraft.world.entity.item.FallingBlockEntity o) throws Throwable {return o.displayFireAnimation();}
        public static boolean func_184213_bq(net.minecraft.world.entity.item.FallingBlockEntity o) throws Throwable {return o.onlyOpCanSetNbt();}
    }

    public static final class world_entity_item_ItemEntity {
        public static float field_70290_d(net.minecraft.world.entity.item.ItemEntity o) {return o.bobOffs;}
        public static void func_174867_a(net.minecraft.world.entity.item.ItemEntity o, int a0) throws Throwable {o.setPickUpDelay(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.item.ItemEntity o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.item.ItemEntity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.item.ItemEntity o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_92058_a(net.minecraft.world.entity.item.ItemEntity o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.setItem(a0);}
        public static net.minecraft.world.item.ItemStack func_92059_d(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {return o.getItem();}
        public static void func_70071_h_(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {o.tick();}
        public static int func_174872_o(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {return o.getAge();}
        public static void func_174869_p(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {o.setDefaultPickUpDelay();}
        public static void func_174868_q(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {o.setNoPickUpDelay();}
        public static void func_174871_r(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {o.setNeverPickUp();}
        public static boolean func_174874_s(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {return o.hasPickUpDelay();}
        public static void func_174873_u(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {o.setExtendedLifetime();}
        public static void func_174870_v(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {o.makeFakeItem();}
        public static void func_70100_b_(net.minecraft.world.entity.item.ItemEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
        public static boolean func_70075_an(net.minecraft.world.entity.item.ItemEntity o) throws Throwable {return o.isAttackable();}
    }

    public static final class world_entity_item_PrimedTnt {
        public static void func_184534_a(net.minecraft.world.entity.item.PrimedTnt o, int a0) throws Throwable {o.setFuse(a0);}
        public static net.minecraft.world.entity.LivingEntity func_94083_c(net.minecraft.world.entity.item.PrimedTnt o) throws Throwable {return o.getOwner();}
        public static int func_184535_k(net.minecraft.world.entity.item.PrimedTnt o) throws Throwable {return o.getFuse();}
        public static void func_70071_h_(net.minecraft.world.entity.item.PrimedTnt o) throws Throwable {o.tick();}
        public static boolean func_70067_L(net.minecraft.world.entity.item.PrimedTnt o) throws Throwable {return o.isPickable();}
    }

    public static final class world_entity_monster_AbstractIllager {
        public static net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose func_193077_p(net.minecraft.world.entity.monster.AbstractIllager o) throws Throwable {return o.getArmPose();}
    }

    public static final class world_entity_monster_AbstractSkeleton {
        public static void func_184201_a(net.minecraft.world.entity.monster.AbstractSkeleton o, net.minecraft.world.entity.EquipmentSlot a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItemSlot(a0, a1);}
        public static void func_82196_d(net.minecraft.world.entity.monster.AbstractSkeleton o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.AbstractSkeleton o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.monster.AbstractSkeleton o) throws Throwable {o.aiStep();}
        public static void func_70098_U(net.minecraft.world.entity.monster.AbstractSkeleton o) throws Throwable {o.rideTick();}
        public static void func_85036_m(net.minecraft.world.entity.monster.AbstractSkeleton o) throws Throwable {o.reassessWeaponGoal();}
    }

    public static final class world_entity_monster_Blaze {
        public static void func_70636_d(net.minecraft.world.entity.monster.Blaze o) throws Throwable {o.aiStep();}
        public static boolean func_70027_ad(net.minecraft.world.entity.monster.Blaze o) throws Throwable {return o.isOnFire();}
    }

    public static final class world_entity_monster_CaveSpider {
        public static boolean func_70652_k(net.minecraft.world.entity.monster.CaveSpider o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
    }

    public static final class world_entity_monster_Creeper {
        public static void func_70829_a(net.minecraft.world.entity.monster.Creeper o, int a0) throws Throwable {o.setSwellDir(a0);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Creeper o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Creeper o) throws Throwable {o.tick();}
        public static float func_70831_j(net.minecraft.world.entity.monster.Creeper o, float a0) throws Throwable {return o.getSwelling(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.monster.Creeper o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static int func_82143_as(net.minecraft.world.entity.monster.Creeper o) throws Throwable {return o.getMaxFallDistance();}
        public static int func_70832_p(net.minecraft.world.entity.monster.Creeper o) throws Throwable {return o.getSwellDir();}
        public static boolean func_146078_ca(net.minecraft.world.entity.monster.Creeper o) throws Throwable {return o.isIgnited();}
        public static void func_146079_cb(net.minecraft.world.entity.monster.Creeper o) throws Throwable {o.ignite();}
        public static boolean func_70650_aV(net.minecraft.world.entity.monster.Creeper o) throws Throwable {return o.canDropMobsSkull();}
        public static void func_175493_co(net.minecraft.world.entity.monster.Creeper o) throws Throwable {o.increaseDroppedSkulls();}
    }

    public static final class world_entity_monster_CrossbowAttackMob {
        public static net.minecraft.world.entity.LivingEntity func_70638_az(net.minecraft.world.entity.monster.CrossbowAttackMob o) throws Throwable {return o.getTarget();}
    }

    public static final class world_entity_monster_Drowned {
        public static void func_82196_d(net.minecraft.world.entity.monster.Drowned o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static boolean func_96092_aw(net.minecraft.world.entity.monster.Drowned o) throws Throwable {return o.isPushedByFluid();}
    }

    public static final class world_entity_monster_ElderGuardian {
        public static int func_175464_ck(net.minecraft.world.entity.monster.ElderGuardian o) throws Throwable {return o.getAttackDuration();}
    }

    public static final class world_entity_monster_EnderMan {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.EnderMan o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.EnderMan o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.EnderMan o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70624_b(net.minecraft.world.entity.monster.EnderMan o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setTarget(a0);}
        public static void func_70636_d(net.minecraft.world.entity.monster.EnderMan o) throws Throwable {o.aiStep();}
        public static boolean func_70823_r(net.minecraft.world.entity.monster.EnderMan o) throws Throwable {return o.isCreepy();}
    }

    public static final class world_entity_monster_Endermite {
        public static void func_70037_a(net.minecraft.world.entity.monster.Endermite o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Endermite o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.monster.Endermite o) throws Throwable {o.aiStep();}
        public static void func_181013_g(net.minecraft.world.entity.monster.Endermite o, float a0) throws Throwable {o.setYBodyRot(a0);}
    }

    public static final class world_entity_monster_Evoker {
        public static void func_70037_a(net.minecraft.world.entity.monster.Evoker o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static boolean func_184191_r(net.minecraft.world.entity.monster.Evoker o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.isAlliedTo(a0);}
    }

    public static final class world_entity_monster_Ghast {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.Ghast o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Ghast o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static boolean func_110182_bF(net.minecraft.world.entity.monster.Ghast o) throws Throwable {return o.isCharging();}
        public static void func_175454_a(net.minecraft.world.entity.monster.Ghast o, boolean a0) throws Throwable {o.setCharging(a0);}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.monster.Ghast o) throws Throwable {return o.getSoundSource();}
        public static int func_70641_bl(net.minecraft.world.entity.monster.Ghast o) throws Throwable {return o.getMaxSpawnClusterSize();}
        public static int func_175453_cd(net.minecraft.world.entity.monster.Ghast o) throws Throwable {return o.getExplosionPower();}
    }

    public static final class world_entity_monster_Guardian {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.Guardian o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Guardian o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70636_d(net.minecraft.world.entity.monster.Guardian o) throws Throwable {o.aiStep();}
        public static float func_175471_a(net.minecraft.world.entity.monster.Guardian o, float a0) throws Throwable {return o.getTailAnimation(a0);}
        public static float func_175469_o(net.minecraft.world.entity.monster.Guardian o, float a0) throws Throwable {return o.getSpikesAnimation(a0);}
        public static float func_175477_p(net.minecraft.world.entity.monster.Guardian o, float a0) throws Throwable {return o.getAttackAnimationScale(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.monster.Guardian o) throws Throwable {return o.getAmbientSoundInterval();}
        public static int func_70646_bf(net.minecraft.world.entity.monster.Guardian o) throws Throwable {return o.getMaxHeadXRot();}
        public static int func_175464_ck(net.minecraft.world.entity.monster.Guardian o) throws Throwable {return o.getAttackDuration();}
        public static boolean func_175472_n(net.minecraft.world.entity.monster.Guardian o) throws Throwable {return o.isMoving();}
        public static boolean func_175474_cn(net.minecraft.world.entity.monster.Guardian o) throws Throwable {return o.hasActiveAttackTarget();}
        public static net.minecraft.world.entity.LivingEntity func_175466_co(net.minecraft.world.entity.monster.Guardian o) throws Throwable {return o.getActiveAttackTarget();}
    }

    public static final class world_entity_monster_Husk {
        public static boolean func_70652_k(net.minecraft.world.entity.monster.Husk o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
    }

    public static final class world_entity_monster_Illusioner {
        public static void func_82196_d(net.minecraft.world.entity.monster.Illusioner o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70636_d(net.minecraft.world.entity.monster.Illusioner o) throws Throwable {o.aiStep();}
        public static net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose func_193077_p(net.minecraft.world.entity.monster.Illusioner o) throws Throwable {return o.getArmPose();}
        public static net.minecraft.world.phys.Vec3[] func_193098_a(net.minecraft.world.entity.monster.Illusioner o, float a0) throws Throwable {return o.getIllusionOffsets(a0);}
        public static net.minecraft.world.phys.AABB func_184177_bl(net.minecraft.world.entity.monster.Illusioner o) throws Throwable {return o.getBoundingBoxForCulling();}
    }

    public static final class world_entity_monster_MagmaCube {
        public static void func_70799_a(net.minecraft.world.entity.monster.MagmaCube o, int a0, boolean a1) throws Throwable {o.setSize(a0, a1);}
        public static boolean func_70027_ad(net.minecraft.world.entity.monster.MagmaCube o) throws Throwable {return o.isOnFire();}
        public static void func_70664_aZ(net.minecraft.world.entity.monster.MagmaCube o) throws Throwable {o.jumpFromGround();}
    }

    public static final class world_entity_monster_Monster {
        public static void func_70636_d(net.minecraft.world.entity.monster.Monster o) throws Throwable {o.aiStep();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.monster.Monster o) throws Throwable {return o.getSoundSource();}
        public static boolean func_146066_aG(net.minecraft.world.entity.monster.Monster o) throws Throwable {return o.shouldDropExperience();}
    }

    public static final class world_entity_monster_PatrollingMonster {
        public static void func_70037_a(net.minecraft.world.entity.monster.PatrollingMonster o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
    }

    public static final class world_entity_monster_Phantom {
        public static boolean func_70112_a(net.minecraft.world.entity.monster.Phantom o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Phantom o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Phantom o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Phantom o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.monster.Phantom o) throws Throwable {o.aiStep();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.monster.Phantom o) throws Throwable {return o.getSoundSource();}
    }

    public static final class world_entity_monster_Pillager {
        public static void func_82196_d(net.minecraft.world.entity.monster.Pillager o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Pillager o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose func_193077_p(net.minecraft.world.entity.monster.Pillager o) throws Throwable {return o.getArmPose();}
        public static int func_70641_bl(net.minecraft.world.entity.monster.Pillager o) throws Throwable {return o.getMaxSpawnClusterSize();}
    }

    public static final class world_entity_monster_RangedAttackMob {
        public static void func_82196_d(net.minecraft.world.entity.monster.RangedAttackMob o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
    }

    public static final class world_entity_monster_Ravager {
        public static void func_70103_a(net.minecraft.world.entity.monster.Ravager o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Ravager o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.monster.Ravager o) throws Throwable {o.aiStep();}
        public static boolean func_70652_k(net.minecraft.world.entity.monster.Ravager o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static int func_184649_cE(net.minecraft.world.entity.monster.Ravager o) throws Throwable {return o.getMaxHeadYRot();}
    }

    public static final class world_entity_monster_Shulker {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.Shulker o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Shulker o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Shulker o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70107_b(net.minecraft.world.entity.monster.Shulker o, double a0, double a1, double a2) throws Throwable {o.setPos(a0, a1, a2);}
        public static void func_70108_f(net.minecraft.world.entity.monster.Shulker o, net.minecraft.world.entity.Entity a0) throws Throwable {o.push(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Shulker o) throws Throwable {o.tick();}
        public static float func_184688_a(net.minecraft.world.entity.monster.Shulker o, float a0) throws Throwable {return o.getClientPeekAmount(a0);}
        public static void func_70642_aH(net.minecraft.world.entity.monster.Shulker o) throws Throwable {o.playAmbientSound();}
        public static int func_70646_bf(net.minecraft.world.entity.monster.Shulker o) throws Throwable {return o.getMaxHeadXRot();}
        public static int func_184649_cE(net.minecraft.world.entity.monster.Shulker o) throws Throwable {return o.getMaxHeadYRot();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.monster.Shulker o) throws Throwable {return o.getSoundSource();}
        public static net.minecraft.core.Direction func_184696_cZ(net.minecraft.world.entity.monster.Shulker o) throws Throwable {return o.getAttachFace();}
        public static net.minecraft.world.item.DyeColor func_190769_dn(net.minecraft.world.entity.monster.Shulker o) throws Throwable {return o.getColor();}
    }

    public static final class world_entity_monster_Silverfish {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.Silverfish o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Silverfish o) throws Throwable {o.tick();}
        public static void func_181013_g(net.minecraft.world.entity.monster.Silverfish o, float a0) throws Throwable {o.setYBodyRot(a0);}
    }

    public static final class world_entity_monster_Slime {
        public static float field_70813_a(net.minecraft.world.entity.monster.Slime o) {return o.targetSquish;}
        public static void field_70813_a(net.minecraft.world.entity.monster.Slime o, float v) {o.targetSquish = v;}
        public static float field_70811_b(net.minecraft.world.entity.monster.Slime o) {return o.squish;}
        public static void field_70811_b(net.minecraft.world.entity.monster.Slime o, float v) {o.squish = v;}
        public static float field_70812_c(net.minecraft.world.entity.monster.Slime o) {return o.oSquish;}
        public static void field_70812_c(net.minecraft.world.entity.monster.Slime o, float v) {o.oSquish = v;}
        public static void func_70799_a(net.minecraft.world.entity.monster.Slime o, int a0, boolean a1) throws Throwable {o.setSize(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Slime o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Slime o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70108_f(net.minecraft.world.entity.monster.Slime o, net.minecraft.world.entity.Entity a0) throws Throwable {o.push(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Slime o) throws Throwable {o.tick();}
        public static int func_70646_bf(net.minecraft.world.entity.monster.Slime o) throws Throwable {return o.getMaxHeadXRot();}
        public static void func_70100_b_(net.minecraft.world.entity.monster.Slime o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
        public static void func_70664_aZ(net.minecraft.world.entity.monster.Slime o) throws Throwable {o.jumpFromGround();}
        public static int func_70809_q(net.minecraft.world.entity.monster.Slime o) throws Throwable {return o.getSize();}
        public static boolean func_189101_db(net.minecraft.world.entity.monster.Slime o) throws Throwable {return o.isTiny();}
    }

    public static final class world_entity_monster_SpellcasterIllager {
        public static void func_70037_a(net.minecraft.world.entity.monster.SpellcasterIllager o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.SpellcasterIllager o) throws Throwable {o.tick();}
        public static net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose func_193077_p(net.minecraft.world.entity.monster.SpellcasterIllager o) throws Throwable {return o.getArmPose();}
        public static boolean func_193082_dl(net.minecraft.world.entity.monster.SpellcasterIllager o) throws Throwable {return o.isCastingSpell();}
    }

    public static final class world_entity_monster_Spider {
        public static boolean func_70687_e(net.minecraft.world.entity.monster.Spider o, net.minecraft.world.effect.MobEffectInstance a0) throws Throwable {return o.canBeAffected(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Spider o) throws Throwable {o.tick();}
        public static void func_70839_e(net.minecraft.world.entity.monster.Spider o, boolean a0) throws Throwable {o.setClimbing(a0);}
        public static boolean func_70617_f_(net.minecraft.world.entity.monster.Spider o) throws Throwable {return o.onClimbable();}
        public static boolean func_70841_p(net.minecraft.world.entity.monster.Spider o) throws Throwable {return o.isClimbing();}
    }

    public static final class world_entity_monster_Spider_SpiderEffectsGroupData {
        public static net.minecraft.core.Holder field_188478_a(net.minecraft.world.entity.monster.Spider.SpiderEffectsGroupData o) {return o.effect;}
        public static void field_188478_a(net.minecraft.world.entity.monster.Spider.SpiderEffectsGroupData o, net.minecraft.core.Holder v) {o.effect = v;}
    }

    public static final class world_entity_monster_Strider {
        public static void func_70037_a(net.minecraft.world.entity.monster.Strider o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Strider o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Strider o) throws Throwable {o.tick();}
        public static boolean func_70877_b(net.minecraft.world.entity.monster.Strider o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static boolean func_70027_ad(net.minecraft.world.entity.monster.Strider o) throws Throwable {return o.isOnFire();}
        public static net.minecraft.world.entity.LivingEntity func_184179_bs(net.minecraft.world.entity.monster.Strider o) throws Throwable {return o.getControllingPassenger();}
        public static boolean func_110257_ck(net.minecraft.world.entity.monster.Strider o) throws Throwable {return o.isSaddled();}
        public static boolean func_184762_da(net.minecraft.world.entity.monster.Strider o) throws Throwable {return o.boost();}
    }

    public static final class world_entity_monster_Vex {
        public static void func_190653_a(net.minecraft.world.entity.monster.Vex o, int a0) throws Throwable {o.setLimitedLife(a0);}
        public static void func_190658_a(net.minecraft.world.entity.monster.Vex o, net.minecraft.world.entity.Mob a0) throws Throwable {o.setOwner(a0);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Vex o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_190651_g(net.minecraft.world.entity.monster.Vex o, net.minecraft.core.BlockPos a0) throws Throwable {o.setBoundOrigin(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Vex o) throws Throwable {o.tick();}
        public static void func_190648_a(net.minecraft.world.entity.monster.Vex o, boolean a0) throws Throwable {o.setIsCharging(a0);}
        public static net.minecraft.world.entity.Mob func_190645_o(net.minecraft.world.entity.monster.Vex o) throws Throwable {return o.getOwner();}
        public static net.minecraft.core.BlockPos func_190646_di(net.minecraft.world.entity.monster.Vex o) throws Throwable {return o.getBoundOrigin();}
        public static boolean func_190647_dj(net.minecraft.world.entity.monster.Vex o) throws Throwable {return o.isCharging();}
    }

    public static final class world_entity_monster_Vindicator {
        public static void func_70037_a(net.minecraft.world.entity.monster.Vindicator o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose func_193077_p(net.minecraft.world.entity.monster.Vindicator o) throws Throwable {return o.getArmPose();}
    }

    public static final class world_entity_monster_Witch {
        public static void func_70103_a(net.minecraft.world.entity.monster.Witch o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_82196_d(net.minecraft.world.entity.monster.Witch o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70636_d(net.minecraft.world.entity.monster.Witch o) throws Throwable {o.aiStep();}
        public static boolean func_184730_o(net.minecraft.world.entity.monster.Witch o) throws Throwable {return o.isDrinkingPotion();}
        public static void func_82197_f(net.minecraft.world.entity.monster.Witch o, boolean a0) throws Throwable {o.setUsingItem(a0);}
    }

    public static final class world_entity_monster_WitherSkeleton {
        public static boolean func_70687_e(net.minecraft.world.entity.monster.WitherSkeleton o, net.minecraft.world.effect.MobEffectInstance a0) throws Throwable {return o.canBeAffected(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.monster.WitherSkeleton o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
    }

    public static final class world_entity_monster_Zoglin {
        public static void func_70103_a(net.minecraft.world.entity.monster.Zoglin o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.monster.Zoglin o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Zoglin o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Zoglin o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_82227_f(net.minecraft.world.entity.monster.Zoglin o, boolean a0) throws Throwable {o.setBaby(a0);}
        public static void func_70636_d(net.minecraft.world.entity.monster.Zoglin o) throws Throwable {o.aiStep();}
        public static boolean func_70652_k(net.minecraft.world.entity.monster.Zoglin o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static boolean func_70631_g_(net.minecraft.world.entity.monster.Zoglin o) throws Throwable {return o.isBaby();}
    }

    public static final class world_entity_monster_Zombie {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.Zombie o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.Zombie o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.Zombie o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_82227_f(net.minecraft.world.entity.monster.Zombie o, boolean a0) throws Throwable {o.setBaby(a0);}
        public static boolean func_175448_a(net.minecraft.world.entity.monster.Zombie o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.canHoldItem(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.Zombie o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.monster.Zombie o) throws Throwable {o.aiStep();}
        public static void func_146070_a(net.minecraft.world.entity.monster.Zombie o, boolean a0) throws Throwable {o.setCanBreakDoors(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.monster.Zombie o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static boolean func_146072_bX(net.minecraft.world.entity.monster.Zombie o) throws Throwable {return o.canBreakDoors();}
        public static boolean func_70631_g_(net.minecraft.world.entity.monster.Zombie o) throws Throwable {return o.isBaby();}
    }

    public static final class world_entity_monster_Zombie_ZombieGroupData {
        public static boolean field_142048_a(net.minecraft.world.entity.monster.Zombie.ZombieGroupData o) {return o.isBaby;}
    }

    public static final class world_entity_monster_ZombieVillager {
        public static void func_70103_a(net.minecraft.world.entity.monster.ZombieVillager o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.monster.ZombieVillager o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.sounds.SoundEvent func_184601_bQ(net.minecraft.world.entity.monster.ZombieVillager o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {return o.getHurtSound(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.monster.ZombieVillager o) throws Throwable {o.tick();}
        public static net.minecraft.sounds.SoundEvent func_184639_G(net.minecraft.world.entity.monster.ZombieVillager o) throws Throwable {return o.getAmbientSound();}
        public static net.minecraft.sounds.SoundEvent func_184615_bR(net.minecraft.world.entity.monster.ZombieVillager o) throws Throwable {return o.getDeathSound();}
        public static float func_70647_i(net.minecraft.world.entity.monster.ZombieVillager o) throws Throwable {return o.getVoicePitch();}
        public static net.minecraft.sounds.SoundEvent func_190731_di(net.minecraft.world.entity.monster.ZombieVillager o) throws Throwable {return o.getStepSound();}
        public static boolean func_82230_o(net.minecraft.world.entity.monster.ZombieVillager o) throws Throwable {return o.isConverting();}
    }

    public static final class world_entity_monster_ZombifiedPiglin {
        public static void func_70037_a(net.minecraft.world.entity.monster.ZombifiedPiglin o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70624_b(net.minecraft.world.entity.monster.ZombifiedPiglin o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setTarget(a0);}
    }

    public static final class world_entity_monster_hoglin_Hoglin {
        public static void func_70103_a(net.minecraft.world.entity.monster.hoglin.Hoglin o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.monster.hoglin.Hoglin o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.hoglin.Hoglin o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.monster.hoglin.Hoglin o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.monster.hoglin.Hoglin o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.monster.hoglin.Hoglin o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.monster.hoglin.Hoglin o) throws Throwable {return o.getSoundSource();}
        public static boolean func_146066_aG(net.minecraft.world.entity.monster.hoglin.Hoglin o) throws Throwable {return o.shouldDropExperience();}
    }

    public static final class world_entity_monster_piglin_AbstractPiglin {
        public static void func_70037_a(net.minecraft.world.entity.monster.piglin.AbstractPiglin o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.entity.LivingEntity func_70638_az(net.minecraft.world.entity.monster.piglin.AbstractPiglin o) throws Throwable {return o.getTarget();}
        public static void func_70642_aH(net.minecraft.world.entity.monster.piglin.AbstractPiglin o) throws Throwable {o.playAmbientSound();}
    }

    public static final class world_entity_monster_piglin_Piglin {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.piglin.Piglin o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static boolean func_184205_a(net.minecraft.world.entity.monster.piglin.Piglin o, net.minecraft.world.entity.Entity a0, boolean a1) throws Throwable {return o.startRiding(a0, a1);}
        public static void func_82196_d(net.minecraft.world.entity.monster.piglin.Piglin o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.monster.piglin.Piglin o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.monster.piglin.Piglin o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_82227_f(net.minecraft.world.entity.monster.piglin.Piglin o, boolean a0) throws Throwable {o.setBaby(a0);}
        public static boolean func_70631_g_(net.minecraft.world.entity.monster.piglin.Piglin o) throws Throwable {return o.isBaby();}
    }

    public static final class world_entity_monster_piglin_PiglinBrute {
        public static boolean func_70097_a(net.minecraft.world.entity.monster.piglin.PiglinBrute o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
    }

    public static final class world_entity_npc_AbstractVillager {
        public static void func_70645_a(net.minecraft.world.entity.npc.AbstractVillager o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static void func_70037_a(net.minecraft.world.entity.npc.AbstractVillager o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70932_a_(net.minecraft.world.entity.npc.AbstractVillager o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.setTradingPlayer(a0);}
        public static void func_110297_a_(net.minecraft.world.entity.npc.AbstractVillager o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.notifyTradeUpdated(a0);}
        public static net.minecraft.world.entity.player.Player func_70931_l_(net.minecraft.world.entity.npc.AbstractVillager o) throws Throwable {return o.getTradingPlayer();}
    }

    public static final class world_entity_npc_ClientSideMerchant {
        public static void func_70932_a_(net.minecraft.world.entity.npc.ClientSideMerchant o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.setTradingPlayer(a0);}
        public static void func_110297_a_(net.minecraft.world.entity.npc.ClientSideMerchant o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.notifyTradeUpdated(a0);}
        public static net.minecraft.world.entity.player.Player func_70931_l_(net.minecraft.world.entity.npc.ClientSideMerchant o) throws Throwable {return o.getTradingPlayer();}
    }

    public static final class world_entity_npc_Villager {
        public static void func_70103_a(net.minecraft.world.entity.npc.Villager o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70645_a(net.minecraft.world.entity.npc.Villager o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static void func_70604_c(net.minecraft.world.entity.npc.Villager o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setLastHurtByMob(a0);}
        public static void func_70037_a(net.minecraft.world.entity.npc.Villager o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70932_a_(net.minecraft.world.entity.npc.Villager o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.setTradingPlayer(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.npc.Villager o) throws Throwable {o.tick();}
        public static boolean func_175555_cq(net.minecraft.world.entity.npc.Villager o) throws Throwable {return o.hasExcessFood();}
        public static boolean func_175557_cr(net.minecraft.world.entity.npc.Villager o) throws Throwable {return o.wantsMoreFood();}
        public static boolean func_175556_cs(net.minecraft.world.entity.npc.Villager o) throws Throwable {return o.hasFarmSeeds();}
    }

    public static final class world_entity_npc_WanderingTrader {
        public static void func_70037_a(net.minecraft.world.entity.npc.WanderingTrader o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.npc.WanderingTrader o) throws Throwable {o.aiStep();}
    }

    public static final class world_entity_player_Abilities {
        public static boolean field_75102_a(net.minecraft.world.entity.player.Abilities o) {return o.invulnerable;}
        public static void field_75102_a(net.minecraft.world.entity.player.Abilities o, boolean v) {o.invulnerable = v;}
        public static boolean field_75100_b(net.minecraft.world.entity.player.Abilities o) {return o.flying;}
        public static void field_75100_b(net.minecraft.world.entity.player.Abilities o, boolean v) {o.flying = v;}
        public static boolean field_75101_c(net.minecraft.world.entity.player.Abilities o) {return o.mayfly;}
        public static void field_75101_c(net.minecraft.world.entity.player.Abilities o, boolean v) {o.mayfly = v;}
        public static boolean field_75098_d(net.minecraft.world.entity.player.Abilities o) {return o.instabuild;}
        public static void field_75098_d(net.minecraft.world.entity.player.Abilities o, boolean v) {o.instabuild = v;}
        public static boolean field_75099_e(net.minecraft.world.entity.player.Abilities o) {return o.mayBuild;}
        public static void field_75099_e(net.minecraft.world.entity.player.Abilities o, boolean v) {o.mayBuild = v;}
        public static float func_75093_a(net.minecraft.world.entity.player.Abilities o) throws Throwable {return o.getFlyingSpeed();}
        public static void func_75091_a(net.minecraft.world.entity.player.Abilities o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.addSaveData(a0);}
        public static float func_75094_b(net.minecraft.world.entity.player.Abilities o) throws Throwable {return o.getWalkingSpeed();}
        public static void func_82877_b(net.minecraft.world.entity.player.Abilities o, float a0) throws Throwable {o.setWalkingSpeed(a0);}
        public static void func_75095_b(net.minecraft.world.entity.player.Abilities o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.loadSaveData(a0);}
    }

    public static final class world_entity_player_Inventory {
        public static net.minecraft.core.NonNullList field_70462_a(net.minecraft.world.entity.player.Inventory o) {return o.items;}
        public static net.minecraft.core.NonNullList field_70460_b(net.minecraft.world.entity.player.Inventory o) {return o.armor;}
        public static net.minecraft.core.NonNullList field_184439_c(net.minecraft.world.entity.player.Inventory o) {return o.offhand;}
        public static int field_70461_c(net.minecraft.world.entity.player.Inventory o) {return o.selected;}
        public static void field_70461_c(net.minecraft.world.entity.player.Inventory o, int v) {o.selected = v;}
        public static net.minecraft.world.entity.player.Player field_70458_d(net.minecraft.world.entity.player.Inventory o) {return o.player;}
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.entity.player.Inventory o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.entity.player.Inventory o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.entity.player.Inventory o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static void func_70455_b(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.entity.player.Inventory a0) throws Throwable {o.replaceWith(a0);}
        public static boolean func_70300_a(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_184434_a(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.setPickedItem(a0);}
        public static float func_184438_a(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getDestroySpeed(a0);}
        public static net.minecraft.nbt.ListTag func_70442_a(net.minecraft.world.entity.player.Inventory o, net.minecraft.nbt.ListTag a0) throws Throwable {return o.save(a0);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.entity.player.Inventory o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static int func_184429_b(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.findSlotMatchingItem(a0);}
        public static void func_70443_b(net.minecraft.world.entity.player.Inventory o, net.minecraft.nbt.ListTag a0) throws Throwable {o.load(a0);}
        public static boolean func_191420_l(net.minecraft.world.entity.player.Inventory o) throws Throwable {return o.isEmpty();}
        public static void func_184430_d(net.minecraft.world.entity.player.Inventory o, int a0) throws Throwable {o.pickSlot(a0);}
        public static boolean func_191971_c(net.minecraft.world.entity.player.Inventory o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.add(a0, a1);}
        public static int func_194014_c(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.findSlotMatchingUnusedItem(a0);}
        public static int func_70432_d(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getSlotWithRemainingSpace(a0);}
        public static net.minecraft.world.item.ItemStack func_70440_f(net.minecraft.world.entity.player.Inventory o, int a0) throws Throwable {return o.getArmor(a0);}
        public static boolean func_70441_a(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.add(a0);}
        public static net.minecraft.world.item.ItemStack func_70448_g(net.minecraft.world.entity.player.Inventory o) throws Throwable {return o.getSelected();}
        public static void func_184437_d(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.removeItem(a0);}
        public static int func_70447_i(net.minecraft.world.entity.player.Inventory o) throws Throwable {return o.getFreeSlot();}
        public static boolean func_70431_c(net.minecraft.world.entity.player.Inventory o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.contains(a0);}
        public static int func_184433_k(net.minecraft.world.entity.player.Inventory o) throws Throwable {return o.getSuitableHotbarSlot();}
        public static void func_70429_k(net.minecraft.world.entity.player.Inventory o) throws Throwable {o.tick();}
        public static void func_70436_m(net.minecraft.world.entity.player.Inventory o) throws Throwable {o.dropAll();}
        public static int func_194015_p(net.minecraft.world.entity.player.Inventory o) throws Throwable {return o.getTimesChanged();}
        public static void func_70296_d(net.minecraft.world.entity.player.Inventory o) throws Throwable {o.setChanged();}
        public static void func_174888_l(net.minecraft.world.entity.player.Inventory o) throws Throwable {o.clearContent();}
        public static int func_70302_i_(net.minecraft.world.entity.player.Inventory o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_entity_player_Inventory_S {
        public static boolean func_184435_e(int a0) throws Throwable {return net.minecraft.world.entity.player.Inventory.isHotbarSlot(a0);}
        public static int func_70451_h() throws Throwable {return net.minecraft.world.entity.player.Inventory.getSelectionSize();}
    }

    public static final class world_entity_player_Player {
        public static net.minecraft.world.inventory.InventoryMenu field_71069_bz(net.minecraft.world.entity.player.Player o) {return o.inventoryMenu;}
        public static net.minecraft.world.inventory.AbstractContainerMenu field_71070_bA(net.minecraft.world.entity.player.Player o) {return o.containerMenu;}
        public static void field_71070_bA(net.minecraft.world.entity.player.Player o, net.minecraft.world.inventory.AbstractContainerMenu v) {o.containerMenu = v;}
        public static float field_71107_bF(net.minecraft.world.entity.player.Player o) {return o.oBob;}
        public static void field_71107_bF(net.minecraft.world.entity.player.Player o, float v) {o.oBob = v;}
        public static float field_71109_bG(net.minecraft.world.entity.player.Player o) {return o.bob;}
        public static void field_71109_bG(net.minecraft.world.entity.player.Player o, float v) {o.bob = v;}
        public static int field_71090_bL(net.minecraft.world.entity.player.Player o) {return o.takeXpDelay;}
        public static void field_71090_bL(net.minecraft.world.entity.player.Player o, int v) {o.takeXpDelay = v;}
        public static double field_71091_bM(net.minecraft.world.entity.player.Player o) {return o.xCloakO;}
        public static void field_71091_bM(net.minecraft.world.entity.player.Player o, double v) {o.xCloakO = v;}
        public static double field_71096_bN(net.minecraft.world.entity.player.Player o) {return o.yCloakO;}
        public static void field_71096_bN(net.minecraft.world.entity.player.Player o, double v) {o.yCloakO = v;}
        public static double field_71097_bO(net.minecraft.world.entity.player.Player o) {return o.zCloakO;}
        public static void field_71097_bO(net.minecraft.world.entity.player.Player o, double v) {o.zCloakO = v;}
        public static double field_71094_bP(net.minecraft.world.entity.player.Player o) {return o.xCloak;}
        public static void field_71094_bP(net.minecraft.world.entity.player.Player o, double v) {o.xCloak = v;}
        public static double field_71095_bQ(net.minecraft.world.entity.player.Player o) {return o.yCloak;}
        public static void field_71095_bQ(net.minecraft.world.entity.player.Player o, double v) {o.yCloak = v;}
        public static double field_71085_bR(net.minecraft.world.entity.player.Player o) {return o.zCloak;}
        public static void field_71085_bR(net.minecraft.world.entity.player.Player o, double v) {o.zCloak = v;}
        public static int field_71068_ca(net.minecraft.world.entity.player.Player o) {return o.experienceLevel;}
        public static void field_71068_ca(net.minecraft.world.entity.player.Player o, int v) {o.experienceLevel = v;}
        public static int field_71067_cb(net.minecraft.world.entity.player.Player o) {return o.totalExperience;}
        public static void field_71067_cb(net.minecraft.world.entity.player.Player o, int v) {o.totalExperience = v;}
        public static float field_71106_cc(net.minecraft.world.entity.player.Player o) {return o.experienceProgress;}
        public static void field_71106_cc(net.minecraft.world.entity.player.Player o, float v) {o.experienceProgress = v;}
        public static net.minecraft.world.entity.projectile.FishingHook field_71104_cf(net.minecraft.world.entity.player.Player o) {return o.fishing;}
        public static void field_71104_cf(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.projectile.FishingHook v) {o.fishing = v;}
        public static void func_70103_a(net.minecraft.world.entity.player.Player o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_184185_a(net.minecraft.world.entity.player.Player o, net.minecraft.sounds.SoundEvent a0, float a1, float a2) throws Throwable {o.playSound(a0, a1, a2);}
        public static void func_175145_a(net.minecraft.world.entity.player.Player o, net.minecraft.stats.Stat a0) throws Throwable {o.resetStat(a0);}
        public static void func_71064_a(net.minecraft.world.entity.player.Player o, net.minecraft.stats.Stat a0, int a1) throws Throwable {o.awardStat(a0, a1);}
        public static void func_70645_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_71009_b(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.Entity a0) throws Throwable {o.crit(a0);}
        public static net.minecraft.world.InteractionResult func_190775_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.Entity a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interactOn(a0, a1);}
        public static void func_184201_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.EquipmentSlot a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItemSlot(a0, a1);}
        public static void func_184819_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.HumanoidArm a0) throws Throwable {o.setMainArm(a0);}
        public static void func_184826_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.animal.horse.AbstractHorse a0, net.minecraft.world.Container a1) throws Throwable {o.openHorseInventory(a0, a1);}
        public static boolean func_96122_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.canHarmPlayer(a0);}
        public static boolean func_175148_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.player.PlayerModelPart a0) throws Throwable {return o.isModelPartShown(a0);}
        public static void func_192024_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.item.ItemStack a0, int a1) throws Throwable {o.onEnchantmentPerformed(a0, a1);}
        public static void func_184814_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.InteractionHand a1) throws Throwable {o.openItemGui(a0, a1);}
        public static net.minecraft.world.entity.item.ItemEntity func_71019_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.item.ItemStack a0, boolean a1) throws Throwable {return o.drop(a0, a1);}
        public static net.minecraft.world.entity.item.ItemEntity func_146097_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.item.ItemStack a0, boolean a1, boolean a2) throws Throwable {return o.drop(a0, a1, a2);}
        public static void func_184809_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.level.BaseCommandBlock a0) throws Throwable {o.openMinecartCommandBlock(a0);}
        public static void func_184824_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.level.block.entity.CommandBlockEntity a0) throws Throwable {o.openCommandBlock(a0);}
        public static void func_189807_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.level.block.entity.StructureBlockEntity a0) throws Throwable {o.openStructureBlock(a0);}
        public static boolean func_175151_a(net.minecraft.world.entity.player.Player o, net.minecraft.core.BlockPos a0, net.minecraft.core.Direction a1, net.minecraft.world.item.ItemStack a2) throws Throwable {return o.mayUseItemAt(a0, a1, a2);}
        public static void func_70037_a(net.minecraft.world.entity.player.Player o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_146105_b(net.minecraft.world.entity.player.Player o, net.minecraft.network.chat.Component a0, boolean a1) throws Throwable {o.displayClientMessage(a0, a1);}
        public static void func_71029_a(net.minecraft.world.entity.player.Player o, net.minecraft.stats.Stat a0) throws Throwable {o.awardStat(a0);}
        public static boolean func_180431_b(net.minecraft.world.entity.player.Player o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {return o.isInvulnerableTo(a0);}
        public static void func_71047_c(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.Entity a0) throws Throwable {o.magicCrit(a0);}
        public static net.minecraft.world.item.ItemStack func_184582_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.EquipmentSlot a0) throws Throwable {return o.getItemBySlot(a0);}
        public static void func_82242_a(net.minecraft.world.entity.player.Player o, int a0) throws Throwable {o.giveExperienceLevels(a0);}
        public static float func_184813_a(net.minecraft.world.entity.player.Player o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getDestroySpeed(a0);}
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getDisplayName();}
        public static void func_71059_n(net.minecraft.world.entity.player.Player o, net.minecraft.world.entity.Entity a0) throws Throwable {o.attack(a0);}
        public static boolean func_191521_c(net.minecraft.world.entity.player.Player o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.addItem(a0);}
        public static boolean func_192027_g(net.minecraft.world.entity.player.Player o, net.minecraft.nbt.CompoundTag a0) throws Throwable {return o.setEntityOnShoulder(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.player.Player o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.player.Player o) throws Throwable {o.aiStep();}
        public static boolean func_71043_e(net.minecraft.world.entity.player.Player o, boolean a0) throws Throwable {return o.canEat(a0);}
        public static void func_175150_k(net.minecraft.world.entity.player.Player o, boolean a0) throws Throwable {o.setReducedDebugInfo(a0);}
        public static void func_85040_s(net.minecraft.world.entity.player.Player o, int a0) throws Throwable {o.setScore(a0);}
        public static void func_71016_p(net.minecraft.world.entity.player.Player o) throws Throwable {o.onUpdateAbilities();}
        public static void func_71020_j(net.minecraft.world.entity.player.Player o, float a0) throws Throwable {o.causeFoodExhaustion(a0);}
        public static void func_85039_t(net.minecraft.world.entity.player.Player o, int a0) throws Throwable {o.increaseScore(a0);}
        public static float func_184825_o(net.minecraft.world.entity.player.Player o, float a0) throws Throwable {return o.getAttackStrengthScale(a0);}
        public static boolean func_175149_v(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isSpectator();}
        public static void func_70098_U(net.minecraft.world.entity.player.Player o) throws Throwable {o.rideTick();}
        public static int func_82147_ab(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getDimensionChangingDelay();}
        public static java.lang.Iterable func_184214_aD(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getHandSlots();}
        public static java.lang.Iterable func_184193_aE(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getArmorSlots();}
        public static boolean func_184812_l_(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isCreative();}
        public static boolean func_96092_aw(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isPushedByFluid();}
        public static boolean func_94059_bO(net.minecraft.world.entity.player.Player o) throws Throwable {return o.shouldShowName();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getSoundSource();}
        public static void func_70664_aZ(net.minecraft.world.entity.player.Player o) throws Throwable {o.jumpFromGround();}
        public static float func_70689_ay(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getSpeed();}
        public static float func_110139_bj(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getAbsorptionAmount();}
        public static net.minecraft.world.entity.HumanoidArm func_184591_cq(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getMainArm();}
        public static int func_71037_bA(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getScore();}
        public static void func_184810_cG(net.minecraft.world.entity.player.Player o) throws Throwable {o.sweepAttack();}
        public static void func_71004_bE(net.minecraft.world.entity.player.Player o) throws Throwable {o.respawn();}
        public static boolean func_175144_cb(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isLocalPlayer();}
        public static com.mojang.authlib.GameProfile func_146103_bH(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getGameProfile();}
        public static boolean func_71026_bH(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isSleepingLongEnough();}
        public static int func_71060_bI(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getSleepTimer();}
        public static int func_175138_ci(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getEnchantmentSeed();}
        public static int func_71050_bK(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getXpNeededForNextLevel();}
        public static net.minecraft.world.food.FoodData func_71024_bL(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getFoodData();}
        public static boolean func_70996_bM(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isHurt();}
        public static boolean func_175142_cm(net.minecraft.world.entity.player.Player o) throws Throwable {return o.mayBuild();}
        public static net.minecraft.world.inventory.PlayerEnderChestContainer func_71005_bN(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getEnderChestInventory();}
        public static net.minecraft.world.scores.Scoreboard func_96123_co(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getScoreboard();}
        public static boolean func_175140_cp(net.minecraft.world.entity.player.Player o) throws Throwable {return o.isReducedDebugInfo();}
        public static net.minecraft.nbt.CompoundTag func_192023_dk(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getShoulderEntityLeft();}
        public static net.minecraft.nbt.CompoundTag func_192025_dl(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getShoulderEntityRight();}
        public static float func_184818_cX(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getCurrentItemAttackStrengthDelay();}
        public static void func_184821_cY(net.minecraft.world.entity.player.Player o) throws Throwable {o.resetAttackStrengthTicker();}
        public static net.minecraft.world.item.ItemCooldowns func_184811_cZ(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getCooldowns();}
        public static float func_184817_da(net.minecraft.world.entity.player.Player o) throws Throwable {return o.getLuck();}
    }

    public static final class world_entity_player_PlayerModelPart {
        public static int func_179327_a(net.minecraft.world.entity.player.PlayerModelPart o) throws Throwable {return o.getMask();}
        public static java.lang.String func_179329_c(net.minecraft.world.entity.player.PlayerModelPart o) throws Throwable {return o.getId();}
        public static net.minecraft.network.chat.Component func_179326_d(net.minecraft.world.entity.player.PlayerModelPart o) throws Throwable {return o.getName();}
    }

    public static final class world_entity_player_StackedContents {
        public static it.unimi.dsi.fastutil.ints.Int2IntMap field_194124_a(net.minecraft.world.entity.player.StackedContents o) {return o.contents;}
        public static void func_194119_a(net.minecraft.world.entity.player.StackedContents o) throws Throwable {o.clear();}
        public static boolean func_194116_a(net.minecraft.world.entity.player.StackedContents o, net.minecraft.world.item.crafting.Recipe a0, it.unimi.dsi.fastutil.ints.IntList a1) throws Throwable {return o.canCraft(a0, a1);}
        public static boolean func_194118_a(net.minecraft.world.entity.player.StackedContents o, net.minecraft.world.item.crafting.Recipe a0, it.unimi.dsi.fastutil.ints.IntList a1, int a2) throws Throwable {return o.canCraft(a0, a1, a2);}
        public static void func_194112_a(net.minecraft.world.entity.player.StackedContents o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.accountStack(a0);}
    }

    public static final class world_entity_player_StackedContents_S {
        public static net.minecraft.world.item.ItemStack func_194115_b(int a0) throws Throwable {return net.minecraft.world.entity.player.StackedContents.fromStackingIndex(a0);}
        public static int func_194113_b(net.minecraft.world.item.ItemStack a0) throws Throwable {return net.minecraft.world.entity.player.StackedContents.getStackingIndex(a0);}
    }

    public static final class world_entity_projectile_AbstractArrow {
        public static net.minecraft.world.entity.projectile.AbstractArrow.Pickup field_70251_a(net.minecraft.world.entity.projectile.AbstractArrow o) {return o.pickup;}
        public static void field_70251_a(net.minecraft.world.entity.projectile.AbstractArrow o, net.minecraft.world.entity.projectile.AbstractArrow.Pickup v) {o.pickup = v;}
        public static int field_70249_b(net.minecraft.world.entity.projectile.AbstractArrow o) {return o.shakeTime;}
        public static void field_70249_b(net.minecraft.world.entity.projectile.AbstractArrow o, int v) {o.shakeTime = v;}
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.AbstractArrow o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70037_a(net.minecraft.world.entity.projectile.AbstractArrow o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70243_d(net.minecraft.world.entity.projectile.AbstractArrow o, boolean a0) throws Throwable {o.setCritArrow(a0);}
        public static void func_70186_c(net.minecraft.world.entity.projectile.AbstractArrow o, double a0, double a1, double a2, float a3, float a4) throws Throwable {o.shoot(a0, a1, a2, a3, a4);}
        public static void func_70239_b(net.minecraft.world.entity.projectile.AbstractArrow o, double a0) throws Throwable {o.setBaseDamage(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.AbstractArrow o) throws Throwable {o.tick();}
        public static void func_70016_h(net.minecraft.world.entity.projectile.AbstractArrow o, double a0, double a1, double a2) throws Throwable {o.lerpMotion(a0, a1, a2);}
        public static double func_70242_d(net.minecraft.world.entity.projectile.AbstractArrow o) throws Throwable {return o.getBaseDamage();}
        public static boolean func_70241_g(net.minecraft.world.entity.projectile.AbstractArrow o) throws Throwable {return o.isCritArrow();}
        public static void func_70100_b_(net.minecraft.world.entity.projectile.AbstractArrow o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
        public static boolean func_70075_an(net.minecraft.world.entity.projectile.AbstractArrow o) throws Throwable {return o.isAttackable();}
    }

    public static final class world_entity_projectile_AbstractArrow_Pickup_S {
        public static net.minecraft.world.entity.projectile.AbstractArrow.Pickup func_188795_a(int a0) throws Throwable {return net.minecraft.world.entity.projectile.AbstractArrow.Pickup.byOrdinal(a0);}
    }

    public static final class world_entity_projectile_AbstractHurtingProjectile {
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.AbstractHurtingProjectile o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.projectile.AbstractHurtingProjectile o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.projectile.AbstractHurtingProjectile o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.AbstractHurtingProjectile o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_Arrow {
        public static void func_70103_a(net.minecraft.world.entity.projectile.Arrow o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_184558_a(net.minecraft.world.entity.projectile.Arrow o, net.minecraft.world.effect.MobEffectInstance a0) throws Throwable {o.addEffect(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.Arrow o) throws Throwable {o.tick();}
        public static int func_184557_n(net.minecraft.world.entity.projectile.Arrow o) throws Throwable {return o.getColor();}
    }

    public static final class world_entity_projectile_DragonFireball {
        public static boolean func_70097_a(net.minecraft.world.entity.projectile.DragonFireball o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
    }

    public static final class world_entity_projectile_EvokerFangs {
        public static void func_70103_a(net.minecraft.world.entity.projectile.EvokerFangs o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static float func_190550_a(net.minecraft.world.entity.projectile.EvokerFangs o, float a0) throws Throwable {return o.getAnimationProgress(a0);}
        public static void func_190549_a(net.minecraft.world.entity.projectile.EvokerFangs o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setOwner(a0);}
        public static net.minecraft.world.entity.LivingEntity func_190552_j(net.minecraft.world.entity.projectile.EvokerFangs o) throws Throwable {return o.getOwner();}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.EvokerFangs o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_EyeOfEnder {
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.EyeOfEnder o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_180465_a(net.minecraft.world.entity.projectile.EyeOfEnder o, net.minecraft.core.BlockPos a0) throws Throwable {o.signalTo(a0);}
        public static void func_70037_a(net.minecraft.world.entity.projectile.EyeOfEnder o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.item.ItemStack func_184543_l(net.minecraft.world.entity.projectile.EyeOfEnder o) throws Throwable {return o.getItem();}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.EyeOfEnder o) throws Throwable {o.tick();}
        public static void func_70016_h(net.minecraft.world.entity.projectile.EyeOfEnder o, double a0, double a1, double a2) throws Throwable {o.lerpMotion(a0, a1, a2);}
        public static boolean func_70075_an(net.minecraft.world.entity.projectile.EyeOfEnder o) throws Throwable {return o.isAttackable();}
    }

    public static final class world_entity_projectile_Fireball {
        public static void func_70037_a(net.minecraft.world.entity.projectile.Fireball o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.item.ItemStack func_184543_l(net.minecraft.world.entity.projectile.Fireball o) throws Throwable {return o.getItem();}
    }

    public static final class world_entity_projectile_FireworkRocketEntity {
        public static void func_70103_a(net.minecraft.world.entity.projectile.FireworkRocketEntity o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.FireworkRocketEntity o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70037_a(net.minecraft.world.entity.projectile.FireworkRocketEntity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.item.ItemStack func_184543_l(net.minecraft.world.entity.projectile.FireworkRocketEntity o) throws Throwable {return o.getItem();}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.FireworkRocketEntity o) throws Throwable {o.tick();}
        public static boolean func_145770_h(net.minecraft.world.entity.projectile.FireworkRocketEntity o, double a0, double a1, double a2) throws Throwable {return o.shouldRender(a0, a1, a2);}
        public static boolean func_70075_an(net.minecraft.world.entity.projectile.FireworkRocketEntity o) throws Throwable {return o.isAttackable();}
    }

    public static final class world_entity_projectile_FishingHook {
        public static void func_70103_a(net.minecraft.world.entity.projectile.FishingHook o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.FishingHook o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70037_a(net.minecraft.world.entity.projectile.FishingHook o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.projectile.FishingHook o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static int func_146034_e(net.minecraft.world.entity.projectile.FishingHook o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.retrieve(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.FishingHook o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_ItemSupplier {
        public static net.minecraft.world.item.ItemStack func_184543_l(net.minecraft.world.entity.projectile.ItemSupplier o) throws Throwable {return o.getItem();}
    }

    public static final class world_entity_projectile_LargeFireball {
        public static void func_70037_a(net.minecraft.world.entity.projectile.LargeFireball o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
    }

    public static final class world_entity_projectile_LlamaSpit {
        public static void func_70071_h_(net.minecraft.world.entity.projectile.LlamaSpit o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_Projectile {
        public static void func_70186_c(net.minecraft.world.entity.projectile.Projectile o, double a0, double a1, double a2, float a3, float a4) throws Throwable {o.shoot(a0, a1, a2, a3, a4);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.Projectile o) throws Throwable {o.tick();}
        public static void func_70016_h(net.minecraft.world.entity.projectile.Projectile o, double a0, double a1, double a2) throws Throwable {o.lerpMotion(a0, a1, a2);}
    }

    public static final class world_entity_projectile_ProjectileUtil_S {
        public static void func_188803_a(net.minecraft.world.entity.Entity a0, float a1) throws Throwable {net.minecraft.world.entity.projectile.ProjectileUtil.rotateTowardsMovement(a0, a1);}
    }

    public static final class world_entity_projectile_ShulkerBullet {
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.ShulkerBullet o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.projectile.ShulkerBullet o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.ShulkerBullet o) throws Throwable {o.tick();}
        public static boolean func_70067_L(net.minecraft.world.entity.projectile.ShulkerBullet o) throws Throwable {return o.isPickable();}
        public static boolean func_70027_ad(net.minecraft.world.entity.projectile.ShulkerBullet o) throws Throwable {return o.isOnFire();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.projectile.ShulkerBullet o) throws Throwable {return o.getSoundSource();}
        public static void func_70623_bb(net.minecraft.world.entity.projectile.ShulkerBullet o) throws Throwable {o.checkDespawn();}
    }

    public static final class world_entity_projectile_SmallFireball {
        public static boolean func_70097_a(net.minecraft.world.entity.projectile.SmallFireball o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
    }

    public static final class world_entity_projectile_Snowball {
        public static void func_70103_a(net.minecraft.world.entity.projectile.Snowball o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
    }

    public static final class world_entity_projectile_SpectralArrow {
        public static void func_70037_a(net.minecraft.world.entity.projectile.SpectralArrow o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.SpectralArrow o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_ThrowableItemProjectile {
        public static void func_70037_a(net.minecraft.world.entity.projectile.ThrowableItemProjectile o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static net.minecraft.world.item.ItemStack func_184543_l(net.minecraft.world.entity.projectile.ThrowableItemProjectile o) throws Throwable {return o.getItem();}
    }

    public static final class world_entity_projectile_ThrowableProjectile {
        public static boolean func_70112_a(net.minecraft.world.entity.projectile.ThrowableProjectile o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.ThrowableProjectile o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_ThrownEgg {
        public static void func_70103_a(net.minecraft.world.entity.projectile.ThrownEgg o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
    }

    public static final class world_entity_projectile_ThrownEnderpearl {
        public static void func_70071_h_(net.minecraft.world.entity.projectile.ThrownEnderpearl o) throws Throwable {o.tick();}
    }

    public static final class world_entity_projectile_ThrownTrident {
        public static void func_70037_a(net.minecraft.world.entity.projectile.ThrownTrident o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.projectile.ThrownTrident o) throws Throwable {o.tick();}
        public static boolean func_145770_h(net.minecraft.world.entity.projectile.ThrownTrident o, double a0, double a1, double a2) throws Throwable {return o.shouldRender(a0, a1, a2);}
        public static void func_70100_b_(net.minecraft.world.entity.projectile.ThrownTrident o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
    }

    public static final class world_entity_projectile_WitherSkull {
        public static boolean func_70097_a(net.minecraft.world.entity.projectile.WitherSkull o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static float func_180428_a(net.minecraft.world.entity.projectile.WitherSkull o, net.minecraft.world.level.Explosion a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.material.FluidState a4, float a5) throws Throwable {return o.getBlockExplosionResistance(a0, a1, a2, a3, a4, a5);}
        public static void func_82343_e(net.minecraft.world.entity.projectile.WitherSkull o, boolean a0) throws Throwable {o.setDangerous(a0);}
        public static boolean func_82342_d(net.minecraft.world.entity.projectile.WitherSkull o) throws Throwable {return o.isDangerous();}
        public static boolean func_70027_ad(net.minecraft.world.entity.projectile.WitherSkull o) throws Throwable {return o.isOnFire();}
    }

    public static final class world_entity_raid_Raider {
        public static void func_70645_a(net.minecraft.world.entity.raid.Raider o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.raid.Raider o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.raid.Raider o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.raid.Raider o) throws Throwable {o.aiStep();}
    }

    public static final class world_entity_raid_Raider_RaiderCelebration {
        public static boolean func_75250_a(net.minecraft.world.entity.raid.Raider.RaiderCelebration o) throws Throwable {return o.canUse();}
        public static void func_75249_e(net.minecraft.world.entity.raid.Raider.RaiderCelebration o) throws Throwable {o.start();}
        public static void func_75251_c(net.minecraft.world.entity.raid.Raider.RaiderCelebration o) throws Throwable {o.stop();}
        public static void func_75246_d(net.minecraft.world.entity.raid.Raider.RaiderCelebration o) throws Throwable {o.tick();}
    }

    public static final class world_entity_vehicle_AbstractMinecart {
        public static net.minecraft.world.phys.Vec3 func_70495_a(net.minecraft.world.entity.vehicle.AbstractMinecart o, double a0, double a1, double a2, double a3) throws Throwable {return o.getPosOffs(a0, a1, a2, a3);}
        public static void func_96095_a(net.minecraft.world.entity.vehicle.AbstractMinecart o, int a0, int a1, int a2, boolean a3) throws Throwable {o.activateMinecart(a0, a1, a2, a3);}
        public static void func_94096_e(net.minecraft.world.entity.vehicle.AbstractMinecart o, boolean a0) throws Throwable {o.setCustomDisplay(a0);}
        public static void func_174899_a(net.minecraft.world.entity.vehicle.AbstractMinecart o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {o.setDisplayBlockState(a0);}
        public static void func_70108_f(net.minecraft.world.entity.vehicle.AbstractMinecart o, net.minecraft.world.entity.Entity a0) throws Throwable {o.push(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {o.tick();}
        public static void func_70016_h(net.minecraft.world.entity.vehicle.AbstractMinecart o, double a0, double a1, double a2) throws Throwable {o.lerpMotion(a0, a1, a2);}
        public static void func_94086_l(net.minecraft.world.entity.vehicle.AbstractMinecart o, int a0) throws Throwable {o.setDisplayOffset(a0);}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getMinecartType();}
        public static net.minecraft.world.level.block.state.BlockState func_174897_t(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getDisplayBlockState();}
        public static net.minecraft.world.phys.Vec3 func_70489_a(net.minecraft.world.entity.vehicle.AbstractMinecart o, double a0, double a1, double a2) throws Throwable {return o.getPos(a0, a1, a2);}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getDefaultDisplayBlockState();}
        public static int func_94099_q(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getDisplayOffset();}
        public static int func_94085_r(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getDefaultDisplayOffset();}
        public static boolean func_94100_s(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.hasCustomDisplay();}
        public static boolean func_70067_L(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.isPickable();}
        public static boolean func_70104_M(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.isPushable();}
        public static net.minecraft.core.Direction func_184172_bi(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getMotionDirection();}
        public static net.minecraft.world.phys.AABB func_184177_bl(net.minecraft.world.entity.vehicle.AbstractMinecart o) throws Throwable {return o.getBoundingBoxForCulling();}
    }

    public static final class world_entity_vehicle_AbstractMinecartContainer {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static void func_94095_a(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.destroy(a0);}
        public static boolean func_70300_a(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static void func_70296_d(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o) throws Throwable {o.setChanged();}
        public static void func_174888_l(net.minecraft.world.entity.vehicle.AbstractMinecartContainer o) throws Throwable {o.clearContent();}
    }

    public static final class world_entity_vehicle_Boat {
        public static boolean func_184457_a(net.minecraft.world.entity.vehicle.Boat o, int a0) throws Throwable {return o.getPaddleState(a0);}
        public static float func_184448_a(net.minecraft.world.entity.vehicle.Boat o, int a0, float a1) throws Throwable {return o.getRowingTime(a0, a1);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.vehicle.Boat o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static void func_184445_a(net.minecraft.world.entity.vehicle.Boat o, boolean a0, boolean a1) throws Throwable {o.setPaddleState(a0, a1);}
        public static void func_184442_a(net.minecraft.world.entity.vehicle.Boat o, boolean a0, boolean a1, boolean a2, boolean a3) throws Throwable {o.setInput(a0, a1, a2, a3);}
        public static net.minecraft.world.item.Item func_184455_j(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.getDropItem();}
        public static float func_184451_k(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.getWaterLevelAbove();}
        public static void func_70108_f(net.minecraft.world.entity.vehicle.Boat o, net.minecraft.world.entity.Entity a0) throws Throwable {o.push(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {o.tick();}
        public static float func_184441_l(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.getGroundFriction();}
        public static void func_184190_l(net.minecraft.world.entity.vehicle.Boat o, net.minecraft.world.entity.Entity a0) throws Throwable {o.onPassengerTurned(a0);}
        public static boolean func_70067_L(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.isPickable();}
        public static boolean func_70104_M(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.isPushable();}
        public static net.minecraft.core.Direction func_184172_bi(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.getMotionDirection();}
        public static net.minecraft.world.entity.LivingEntity func_184179_bs(net.minecraft.world.entity.vehicle.Boat o) throws Throwable {return o.getControllingPassenger();}
    }
}
