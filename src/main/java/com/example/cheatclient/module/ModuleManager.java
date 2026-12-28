package com.example.cheatclient.module;

import com.example.cheatclient.module.modules.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Хранит все модули. */
public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    private ModuleManager() {
    }

    public static void init() {
        Collections.addAll(MODULES,
                new KillAura(), new Fly(), new Speed(), new ESP(),
                new XRay(), new AutoTotem(), new NoFall(), new Fullbright());
    }

    public static List<Module> all() {
        return MODULES;
    }
}
