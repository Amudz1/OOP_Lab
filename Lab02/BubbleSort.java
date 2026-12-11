import java.util.Arrays;
import java.util.Scanner;

public class BubbleSort {
    static void sort(int[] numbers) {
        for (int end = numbers.length - 1; end > 0; end--) {
            boolean swapped = false;
            for (int i = 0; i < end; i++) {
                if (numbers[i] > numbers[i + 1]) {
                    int temp = numbers[i];
                    numbers[i] = numbers[i + 1];
                    numbers[i + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    static int[] readNumbers(String line) {
        String text = line.strip();
        if (text.isEmpty()) {
            return new int[0];
        }
        String[] parts = text.split("\\s+");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            numbers[i] = Integer.parseInt(parts[i]);
        }
        return numbers;
    }

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Введите целые числа через пробел:");
            while (input.hasNextLine()) {
                try {
                    int[] numbers = readNumbers(input.nextLine());
                    sort(numbers);
                    System.out.println("После сортировки: " + Arrays.toString(numbers));
                    return;
                } catch (NumberFormatException ex) {
                    System.out.println("Ошибка ввода. Введите заново строку целых чисел типа int:");
                }
            }
        }
    }
}
