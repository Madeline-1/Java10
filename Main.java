import java.io.*;
import java.util.*;
import java.util.logging.*;

public class Main {
    static final Logger LOG = Logger.getLogger(Main.class.getName());

    static FileHandler setupLogging() throws IOException {
        LOG.setUseParentHandlers(false);
        LOG.setLevel(Level.FINE);

        ConsoleHandler console = new ConsoleHandler();
        console.setLevel(Level.WARNING);
        LOG.addHandler(console);

        FileHandler file = new FileHandler("app.log", true);
        file.setLevel(Level.FINE);
        file.setEncoding("UTF-8");
        file.setFormatter(new SimpleFormatter());
        LOG.addHandler(file);
        return file;
    }

    public static void main(String[] args) throws IOException {
        FileHandler file = setupLogging();
        BookModel model = new BookModel();
        BookView view = new BookView();
        LOG.info("Program started");
        LOG.finest("Filtered by logger");
        try {
            while (true) {
                view.message(view.text("menu"));
                String choice = view.input.nextLine().trim();
                LOG.fine("Selected menu option: " + choice);
                try {
                    if (choice.equals("0")) {
                        break;
                    } else if (choice.equals("1") || choice.equals("2")
                            || choice.equals("3")) {
                        view.message(view.text("search"));
                        String value = view.input.nextLine().trim();
                        Book[] found = model.find(choice, value);
                        view.show(found);
                        LOG.info("Search completed, results: " + found.length);
                    } else if (choice.equals("4")) {
                        model.sort();
                        view.message(view.text("sorted"));
                        view.show(model.books);
                        LOG.info("Books sorted");
                    } else if (choice.equals("5")) {
                        view.message(view.text("path"));
                        FileWork.save(model.books, view.input.nextLine().trim());
                        view.message(view.text("saved"));
                        LOG.info("Books saved");
                    } else if (choice.equals("6")) {
                        view.message(view.text("path"));
                        model.books = FileWork.load(view.input.nextLine().trim());
                        view.message(view.text("loaded"));
                        LOG.info("Books loaded");
                    } else if (choice.equals("7")) {
                        view.message(view.text("language"));
                        String lang = view.input.nextLine().trim();
                        if (lang.equals("1") || lang.equals("2")) {
                            view.setLanguage(lang.equals("1") ? "uk" : "en");
                            LOG.info("Language changed");
                        } else {
                            LOG.warning(view.text("invalidLanguage"));
                        }
                    } else {
                        LOG.warning(view.text("invalidChoice"));
                    }
                } catch (Exception e) {
                    LOG.severe(view.text("error") + " " + e.getMessage());
                }
            }
        } finally {
            LOG.info("Program finished");
            file.close();
        }
    }
}

class Book implements Serializable {
    String title;
    String author;
    String publisher;
    int year;
    int pages;
    double price;

    Book(String title, String author, String publisher,
         int year, int pages, double price) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.year = year;
        this.pages = pages;
        this.price = price;
    }

    public String toString() {
        return title + " | " + author + " | " + publisher
                + " | " + year + " | " + pages + " | " + price;
    }
}

class BookModel {
    Book[] books = {
            new Book("Основи Java", "Іваненко", "Освіта", 2020, 250, 300),
            new Book("Алгоритми", "Петренко", "Знання", 2022, 320, 450),
            new Book("Бази даних", "Коваль", "Світ", 2019, 280, 350),
            new Book("Математика", "Іваненко", "Знання", 2015, 200, 220),
            new Book("Мережі", "Петренко", "Освіта", 2023, 310, 420),
            new Book("Веброзробка", "Коваль", "Світ", 2024, 350, 500),
            new Book("Фізика", "Іваненко", "Освіта", 2018, 190, 200),
            new Book("Історія", "Коваль", "Знання", 2021, 260, 280),
            new Book("Англійська мова", "Петренко", "Світ", 2017, 210, 250),
            new Book("Програмування", "Іваненко", "Освіта", 2025, 400, 600)
    };

    Book[] find(String type, String value) {
        ArrayList<Book> result = new ArrayList<>();

        for (Book book : books) {
            boolean found = false;

            if (type.equals("1")) {
                found = book.author.equalsIgnoreCase(value);
            } else if (type.equals("2")) {
                found = book.publisher.equalsIgnoreCase(value);
            } else if (type.equals("3")) {
                int year = Integer.parseInt(value);
                found = book.year > year;
            }

            if (found) {
                result.add(book);
            }
        }

        return result.toArray(new Book[0]);
    }

    void sort() {
        Arrays.sort(books, new PublisherComparator());
    }
}

class PublisherComparator implements Comparator<Book> {
    public int compare(Book first, Book second) {
        return first.publisher.compareTo(second.publisher);
    }
}

class BookView {
    Scanner input = new Scanner(System.in);
    ResourceBundle bundle = ResourceBundle.getBundle(
            "location.messages", Locale.forLanguageTag("uk"));

    void setLanguage(String lang) {
        bundle = ResourceBundle.getBundle(
                "location.messages", Locale.forLanguageTag(lang));
    }

    String text(String key) {
        return bundle.getString(key);
    }

    void message(String text) {
        System.out.println(text);
    }

    void show(Book[] books) {
        if (books.length == 0) {
            message(text("notFound"));
            return;
        }
        message(text("columns"));
        for (Book book : books) {
            message(book.toString());
        }
    }
}

class FileWork {
    static void save(Book[] books, String path) throws IOException {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(path))) {
            output.writeObject(books);
        }
    }

    static Book[] load(String path)
            throws IOException, ClassNotFoundException {
        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(path))) {
            return (Book[]) input.readObject();
        }
    }
}
