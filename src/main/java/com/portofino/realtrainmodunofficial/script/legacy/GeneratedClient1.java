package com.portofino.realtrainmodunofficial.script.legacy;

/** SRG 名 → 1.21.1 の同じ処理。自動生成。手で直す物は Legacy*Members に書く (そちらが優先)。 */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedClient1 {
    private GeneratedClient1() {
    }

    public static final class client_tutorial_PunchTreeTutorialStepInstance {
        public static void func_193245_a(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o) throws Throwable {o.tick();}
        public static void func_193252_a(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193250_a(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, float a3) throws Throwable {o.onDestroyBlock(a0, a1, a2, a3);}
        public static void func_193248_b(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o) throws Throwable {o.clear();}
    }

    public static final class client_tutorial_Tutorial {
        public static void func_193296_a(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.onOpenInventory();}
        public static void func_193301_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193297_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.world.phys.HitResult a1) throws Throwable {o.onLookAt(a0, a1);}
        public static void func_193294_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, float a3) throws Throwable {o.onDestroyBlock(a0, a1, a2, a3);}
        public static void func_193293_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.player.Input a0) throws Throwable {o.onInput(a0);}
        public static void func_193292_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.tutorial.TutorialSteps a0) throws Throwable {o.setStep(a0);}
        public static void func_193300_b(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.stop();}
        public static void func_193302_c(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.start();}
        public static void func_193303_d(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.tick();}
        public static net.minecraft.client.Minecraft func_193295_e(net.minecraft.client.tutorial.Tutorial o) throws Throwable {return o.getMinecraft();}
    }

    public static final class client_tutorial_Tutorial_S {
        public static net.minecraft.network.chat.Component func_193291_a(java.lang.String a0) throws Throwable {return net.minecraft.client.tutorial.Tutorial.key(a0);}
    }

    public static final class client_tutorial_TutorialStepInstance {
        public static void func_193245_a(net.minecraft.client.tutorial.TutorialStepInstance o) throws Throwable {o.tick();}
        public static void func_193252_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193246_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.world.phys.HitResult a1) throws Throwable {o.onLookAt(a0, a1);}
        public static void func_193250_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, float a3) throws Throwable {o.onDestroyBlock(a0, a1, a2, a3);}
        public static void func_193247_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.client.player.Input a0) throws Throwable {o.onInput(a0);}
        public static void func_193248_b(net.minecraft.client.tutorial.TutorialStepInstance o) throws Throwable {o.clear();}
        public static void func_193251_c(net.minecraft.client.tutorial.TutorialStepInstance o) throws Throwable {o.onOpenInventory();}
    }

    public static final class client_tutorial_TutorialSteps {
        public static java.lang.String func_193308_a(net.minecraft.client.tutorial.TutorialSteps o) throws Throwable {return o.getName();}
        public static net.minecraft.client.tutorial.TutorialStepInstance func_193309_a(net.minecraft.client.tutorial.TutorialSteps o, net.minecraft.client.tutorial.Tutorial a0) throws Throwable {return o.create(a0);}
    }

    public static final class client_tutorial_TutorialSteps_S {
        public static net.minecraft.client.tutorial.TutorialSteps func_193307_a(java.lang.String a0) throws Throwable {return net.minecraft.client.tutorial.TutorialSteps.getByName(a0);}
    }
}
