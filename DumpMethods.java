
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.io.File;

public class DumpMethods {
    public static void main(String[] args) throws Exception {
        File f = new File("C:/ProjectSymlink/TetraTinkersTweaks/libs/TConstruct-1.20.1-3.11.2.166.jar");
        URL[] urls = { f.toURI().toURL() };
        URLClassLoader loader = new URLClassLoader(urls);
        Class<?> cls = loader.loadClass("slimeknights.tconstruct.library.tools.nbt.ModifierNBT");
        for (Method m : cls.getDeclaredMethods()) {
            System.out.println(m.toString());
        }
    }
}

