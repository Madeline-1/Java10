import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Scanner;

public class ReflectionDemo {
    static void change(String text) throws ReflectiveOperationException {
        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true);
        Object data = value.get(text);

        if (data instanceof char[]) {
            Arrays.fill((char[]) data, 'X');
        } else {
            byte[] bytes = (byte[]) data;
            char[] chars = new char[text.length()];
            // Preserve the internal encoding of the original string.
            Arrays.fill(chars, bytes.length == text.length() ? 'X' : 'Ж');
            byte[] replacement = (byte[]) value.get(new String(chars));
            System.arraycopy(replacement, 0, bytes, 0, bytes.length);
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner input = new Scanner(System.in);
        String literal = "Example10";
        System.out.println("Літерал до зміни: " + literal);
        change(literal);
        System.out.println("Літерал після зміни: " + literal);

        System.out.print("Введіть рядок: ");
        String text = input.nextLine();
        System.out.println("До зміни: " + text);
        change(text);
        System.out.println("Після зміни: " + text);
    }
}
