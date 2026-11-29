package h.i.b;

import java.util.List;

public class App {
    public static void main(String[] args) {
        StudentDao dao = new StudentDao();

        // CREATE
        dao.save(new Student(1, "somil", "noida"));
        System.out.println("created -> " + dao.get(1));

        // CREATE a throwaway row, used below to demonstrate DELETE
        dao.save(new Student(2, "rahul", "delhi"));

        // READ one
        Student somil = dao.get(1);
        System.out.println("read    -> " + somil);

        // READ all
        List<Student> all = dao.getAll();
        System.out.println("read all-> " + all);

        // UPDATE
        somil.setCity("greater noida");
        dao.update(somil);
        System.out.println("updated -> " + dao.get(1));

        // DELETE
        System.out.println("deleted -> " + dao.delete(2));
        System.out.println("after delete -> " + dao.getAll());

        HibernateUtil.shutdown();
    }
}
