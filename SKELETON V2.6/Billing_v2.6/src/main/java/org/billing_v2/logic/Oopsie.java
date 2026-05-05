package org.billing_v2.logic;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Oopsie {
    private int id;
    private String title;
    private String description;

    public Oopsie(int id) {loadErrorFromProperties(id);}

    /*private void loadErrorFromProperties(int id) {
        Properties properties = new Properties();
        try {
            // Obtener la ruta absoluta del archivo .properties
            ClassLoader classLoader = getClass().getClassLoader();
            String propertiesFile = classLoader.getResource("errorLog.properties").getFile();

            // Cargar el archivo properties
            FileInputStream fileInputStream = new FileInputStream(propertiesFile);
            properties.load(fileInputStream);
            fileInputStream.close();

            // Obtener los valores del error con el ID proporcionado
            String idKey = "error." + id + ".id";
            String titleKey = "error." + id + ".title";
            String descriptionKey = "error." + id + ".description";

            // Setear los valores del error
            this.id = Integer.parseInt(properties.getProperty(idKey));
            this.title = properties.getProperty(titleKey);
            this.description = properties.getProperty(descriptionKey);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }*/
    private void loadErrorFromProperties(int id) {
        Properties properties = new Properties();
        try {
            // Cargar el archivo properties como un recurso de entrada
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("errorLog.properties");
            if (inputStream != null) {
                properties.load(inputStream);
                inputStream.close();

                // Obtener los valores del error con el ID proporcionado
                String idKey = "error." + id + ".id";
                String titleKey = "error." + id + ".title";
                String descriptionKey = "error." + id + ".description";

                // Setear los valores del error
                this.id = Integer.parseInt(properties.getProperty(idKey));
                this.title = properties.getProperty(titleKey);
                this.description = properties.getProperty(descriptionKey);
            } else {
                System.out.println("No se pudo cargar el archivo properties.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}

    public String getTitle() {return title;}

    public void setTitle(String title) {this.title = title;}

    public String getDescription() {return description;}

    public void setDescription(String description) {this.description = description;}
}
