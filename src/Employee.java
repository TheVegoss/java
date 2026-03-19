public class Employee {
    private String name;
    private int age;
    private String position;
    private double salary;

    public Employee(String name, int age, String position, double salary) {
        this.name = name;
        this.age = age;
        this.position = position;
        this.salary = salary;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPosition() { return position; }
    public double getSalary() { return salary; }

    @Override
    public String toString() {
        return name + ", " + age + " лет, " + position + ", " + salary + " руб.";
    }

    public String toFileString() {
        return name + ";" + age + ";" + position + ";" + salary;
    }

    public static Employee fromFileString(String line) {
        String[] parts = line.split(";");
        String name = parts[0];
        int age = Integer.parseInt(parts[1]);
        String position = parts[2];
        double salary = Double.parseDouble(parts[3]);
        return new Employee(name, age, position, salary);
    }
}