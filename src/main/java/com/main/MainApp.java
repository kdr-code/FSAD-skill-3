package com.main;

import java.util.List;
import java.util.Scanner;
import org.hibernate.Session;
import com.product.entity.HibernateUtil;
import com.product.entity.Product;

public class MainApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        do {

            System.out.println("\n===== SKILL 3 - HQL MENU =====");
            System.out.println("1. Sort By Price ASC");
            System.out.println("2. Sort By Price DESC");
            System.out.println("3. Sort By Quantity (Highest First)");
            System.out.println("4. Pagination - First 3 Products");
            System.out.println("5. Pagination - Next 3 Products");
            System.out.println("6. Count Total Products");
            System.out.println("7. Count Products Where Quantity > 0");
            System.out.println("8. Count Products Grouped By Description");
            System.out.println("9. Min and Max Price");
            System.out.println("10. Group By Description");
            System.out.println("11. Filter By Price Range");
            System.out.println("12. LIKE Queries");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            Session session = HibernateUtil.getSessionFactory().openSession();

            switch (choice) {

                case 1:
                    List<Product> asc = session
                            .createQuery("from Product order by price asc", Product.class)
                            .list();
                    asc.forEach(p -> 
                        System.out.println(p.getPid()+" "+p.getPname()+" "+p.getPrice()));
                    break;

                case 2:
                    List<Product> desc = session
                            .createQuery("from Product order by price desc", Product.class)
                            .list();
                    desc.forEach(p -> 
                        System.out.println(p.getPid()+" "+p.getPname()+" "+p.getPrice()));
                    break;

                case 3:
                    List<Product> qty = session
                            .createQuery("from Product order by quantity desc", Product.class)
                            .list();
                    qty.forEach(p -> 
                        System.out.println(p.getPid()+" "+p.getPname()+" "+p.getQuantity()));
                    break;

                case 4:
                    List<Product> first3 = session
                            .createQuery("from Product", Product.class)
                            .setFirstResult(0)
                            .setMaxResults(3)
                            .list();
                    first3.forEach(p -> 
                        System.out.println(p.getPid()+" "+p.getPname()));
                    break;

                case 5:
                    List<Product> next3 = session
                            .createQuery("from Product", Product.class)
                            .setFirstResult(3)
                            .setMaxResults(3)
                            .list();
                    next3.forEach(p -> 
                        System.out.println(p.getPid()+" "+p.getPname()));
                    break;

                case 6:
                    Long total = session
                            .createQuery("select count(*) from Product", Long.class)
                            .uniqueResult();
                    System.out.println("Total Products: " + total);
                    break;

                case 7:
                    Long available = session
                            .createQuery("select count(*) from Product where quantity > 0", Long.class)
                            .uniqueResult();
                    System.out.println("Products with Quantity > 0: " + available);
                    break;

                case 8:
                    List<Object[]> groupCount = session.createQuery("select pdescription, count(*) from Product group by pdescription").list();
                    for (Object[] row : groupCount) {
                        System.out.println(row[0] + " -> " + row[1]);
                    }
                    break;

                case 9:
                    Object[] minMax = session
                            .createQuery("select min(price), max(price) from Product", Object[].class)
                            .uniqueResult();
                    System.out.println("Minimum Price: " + minMax[0]);
                    System.out.println("Maximum Price: " + minMax[1]);
                    break;

                case 10:
                    List<Object[]> groupBy = session
                            .createQuery("select pdescription, count(*) from Product group by pdescription")
                            .list();
                    groupBy.forEach(row ->
                        System.out.println(row[0] + " -> " + row[1]));
                    break;

                case 11:
                    System.out.print("Enter Min Price: ");
                    int min = sc.nextInt();
                    System.out.print("Enter Max Price: ");
                    int max = sc.nextInt();

                    List<Product> range = session
                            .createQuery("from Product where price between :min and :max", Product.class)
                            .setParameter("min", min)
                            .setParameter("max", max)
                            .list();

                    range.forEach(p ->
                        System.out.println(p.getPid()+" "+p.getPname()+" "+p.getPrice()));
                    break;

                case 12:
                    sc.nextLine();
                    System.out.print("Enter pattern (example A% or %A or %lap%): ");
                    String pattern = sc.nextLine();

                    List<Product> like = session
                            .createQuery("from Product where pname like :pat", Product.class)
                            .setParameter("pat", pattern)
                            .list();

                    like.forEach(p ->
                        System.out.println(p.getPid()+" "+p.getPname()));
                    break;

                case 0:
                    System.out.println("Exiting...");
                    HibernateUtil.getSessionFactory().close();
                    break;

                default:
                    System.out.println("Invalid Choice");
            }

            session.close();

        } while (choice != 0);

        sc.close();
    }
}