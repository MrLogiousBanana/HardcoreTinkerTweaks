import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.io.File;

public class TestReflect {
    public static void main(String[] args) throws Exception {
        File file = new File("temp_tinkers/TConstruct-1.20.1-3.11.2.166.jar");
        URL url = file.toURI().toURL();
        URLClassLoader cl = new URLClassLoader(new URL[]{url});
        Class<?> cls = cl.loadClass("slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook");
        for (Method m : cls.getDeclaredMethods()) {
            System.out.println(m.toString());
        }
    }
}