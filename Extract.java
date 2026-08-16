import java.util.zip.*;
import java.io.*;

public class Extract {
    public static void main(String[] args) throws Exception {
        ZipFile zip = new ZipFile(args[0]);
        for (String name : new String[]{"data/tconstruct/tinkering/materials/stats/rock.json", "data/tconstruct/tinkering/materials/stats/flint.json", "data/tconstruct/tinkering/materials/stats/wood.json"}) {
            System.out.println("--- " + name + " ---");
            ZipEntry entry = zip.getEntry(name);
            if (entry != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(zip.getInputStream(entry)));
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
                reader.close();
            } else {
                System.out.println("Not found");
            }
        }
        zip.close();
    }
}
