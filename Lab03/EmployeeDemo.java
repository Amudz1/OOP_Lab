class Employee {
    protected String name;
    protected double baseSalary;
    protected double bonus;

    public Employee(String name, double baseSalary, double bonus) {
        if (baseSalary < 0 || bonus < 0) {
            throw new IllegalArgumentException("Зарплата и премия не могут быть отрицательными");
        }
        this.name = name;
        this.baseSalary = baseSalary;
        this.bonus = bonus;
    }

    public Employee(String name, double baseSalary) {
        this(name, baseSalary, 0.0);
    }

    public String getName() {
        return name;
    }

    public double calculateSalary() {
        return baseSalary + bonus;
    }

    public void printInfo() {
        System.out.printf("Сотрудник: %s | Итоговая зарплата: %.2f%n", name, calculateSalary());
    }
}

class Manager extends Employee {
    private int teamSize;
    private double teamBonusPerPerson;

    public Manager(String name, double baseSalary, double bonus, int teamSize, double teamBonusPerPerson) {
        super(name, baseSalary, bonus);
        this.teamSize = Math.max(0, teamSize);
        this.teamBonusPerPerson = Math.max(0, teamBonusPerPerson);
    }

    @Override
    public double calculateSalary() {
        return baseSalary + bonus + (teamSize * teamBonusPerPerson);
    }

    @Override
    public void printInfo() {
        System.out.printf("Менеджер: %s (команда: %d чел.) | Зарплата с премией: %.2f%n",
                name, teamSize, calculateSalary());
    }
}

class Developer extends Employee {
    private String language;
    private int completedTasks;
    private double bonusPerTask;

    public Developer(String name, double baseSalary, double bonus, String language, int completedTasks, double bonusPerTask) {
        super(name, baseSalary, bonus);
        this.language = language;
        this.completedTasks = Math.max(0, completedTasks);
        this.bonusPerTask = Math.max(0, bonusPerTask);
    }

    @Override
    public double calculateSalary() {
        return baseSalary + bonus + (completedTasks * bonusPerTask);
    }

    @Override
    public void printInfo() {
        System.out.printf("Разработчик: %s (%s, задач: %d) | Зарплата с премией: %.2f%n",
                name, language, completedTasks, calculateSalary());
    }
}

public class EmployeeDemo {
    public static void main(String[] args) {
        Employee[] staff = {
            new Employee("Иван Петров", 60000, 5000),
            new Manager("Анна Смирнова", 95000, 15000, 6, 3000),
            new Developer("Дмитрий Соколов", 110000, 10000, "Java", 12, 1500),
            new Developer("Ольга Морозова", 105000, 8000, "C#", 8, 1500)
        };

        double totalPayroll = 0;
        for (Employee emp : staff) {
            emp.printInfo();
            totalPayroll += emp.calculateSalary();
        }
        System.out.printf("Общий фонд оплаты труда: %.2f%n", totalPayroll);
    }
}
