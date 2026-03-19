import java.util.ArrayList;
import java.util.List;

public class EmployeeManager {
    private List<Employee> employees = new ArrayList<>();

    public void add(Employee emp) {
        employees.add(emp);
    }

    public List<Employee> getAll() {
        return new ArrayList<>(employees);
    }

    public Employee findByName(String name) {
        for (Employee e : employees) {
            if (e.getName().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }

    public boolean remove(String name) {
        Employee toRemove = findByName(name);
        if (toRemove != null) {
            employees.remove(toRemove);
            return true;
        }
        return false;
    }

    public void clear() {
        employees.clear();
    }

    public int getCount() {
        return employees.size();
    }
}