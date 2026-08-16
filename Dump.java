import java.lang.reflect.Method;
public class Dump {
    public static void main(String[] args) throws Exception {
        Class<?> clazz = Class.forName("slimeknights.tconstruct.library.tools.nbt.ToolStack");
        for (Method m : clazz.getMethods()) {
            System.out.println(m.getName() + " " + m.getParameterCount());
        }
    }
}
