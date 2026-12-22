package com.desenhamod;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("desenhamod")
public class DesenhaMod {
    public DesenhaMod() {
        if (FMLEnvironment.dist == Dist.CLIENT) Cliente.iniciar();
    }
}
