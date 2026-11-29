package h.i.b;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

/**
 * Builds the SessionFactory once and hands the same instance to everyone.
 *
 * <p>Database credentials are not stored in hibernate.cfg.xml. They come from
 * DB_USER and DB_PASSWORD, resolved by {@link Env} from the .env file or the
 * real environment, so the config file is safe to commit.
 */
public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    private static SessionFactory buildSessionFactory() {
        Configuration cfg = new Configuration().configure();
        cfg.setProperty(Environment.USER, Env.require("DB_USER"));
        cfg.setProperty(Environment.PASS, Env.require("DB_PASSWORD"));

        // Optional override, handy when pointing at a different server.
        String url = Env.get("DB_URL");
        if (url != null && !url.isBlank()) {
            cfg.setProperty(Environment.URL, url);
        }

        return cfg.buildSessionFactory();.gitignore

    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        SESSION_FACTORY.close();
    }
}
