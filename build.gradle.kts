plugins {
    id("st.evening.mc.prelude.build") version "1.0.2"
    id("st.evening.kt.invokecontrol") version "2.4.20-0.1.0"
    id("maven-publish")
}

val projectModId: String = "overtureattributes"
group = "st.evening.mc.overture.attributes"
version = "1.0.0"

preludeBuild {
    modId = projectModId
    mod {
        constantsClass = "OvertureAttributesConst"
        accessTransformerFile = "${projectModId}_at.cfg"
    }
    minecraft {
        mcVersion = "1.12.2"
        deobf {
            mappingsChannel = "stable"
            mappingsVersion = "39"
        }
    }
    presets {
        prelude {
            enable = true
        }
        mixin {
            enable = true
            mixinConfigs.add("$projectModId.mixin.json")
        }
    }
}

repositories {
    maven {
        name = "ModMaven"
        url = uri("https://modmaven.dev/")
    }
}

dependencies {
    api("st.evening.kt.invokecontrol:kt-invoke-control-lib:0.1.0")
    compileOnly(rfg.deobf("morph.avaritia:Avaritia:1.12.2-3.3.0.33:universal") as String) {
        exclude(group = "codechicken")
    }
}
