package org.example.web;

import org.example.repository.Database;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** Initializes the SQLite schema once when the web application starts. */
@WebListener
public class DatabaseInitializer implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        try {
            Database.initialize();
            event.getServletContext().log("SQLite database initialized.");
        } catch (Exception e) {
            event.getServletContext().log("Database initialization failed.", e);
            throw new IllegalStateException("Cannot initialize database", e);
        }
    }
}