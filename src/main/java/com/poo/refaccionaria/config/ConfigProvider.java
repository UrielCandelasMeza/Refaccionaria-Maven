package com.poo.refaccionaria.config;

import com.poo.refaccionaria.models.AdminModel;
import com.poo.refaccionaria.models.UserModel;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.Optional;


/**
 *  <h1>ConfigProvider</h1>
 *  <p>
 *      Esta clase se dedica a proveer la configuracion directamente hacia hibernate
 *      provocando desacoplamiento de hibernate y las clases principales haciendo
 *      mas facil de cambiar de ORM o algo asi en un momento dado.
 *  </p>
 *
 * */
public class ConfigProvider {

    // Atributos
    private static final ConfigProvider INSTANCE = new ConfigProvider();
    private volatile SessionFactory sessionFactory;

    // Metodos

    private ConfigProvider() {
    }


    /** Es el metodo static que devuelve una construccion del objeto
     *  evitando que el desarrollador cree una instancia y facilitando
     *  la programacion. Siempre devuelve la misma instancia.
     * */
    public static ConfigProvider getConfigProvider() {
        return INSTANCE;
    }

    /** Es un metodo <b>SessionFactory</b> que se dedica a obtener la sessionFactory
     *  si no existe la sessionFactory la crea
     *  si existe devuelve el sessionFactory
     * */
    public SessionFactory getSessionFactory() {
        if (this.sessionFactory == null) {
            synchronized (ConfigProvider.class) {
                if (this.sessionFactory == null) {
                    createSessionFactory();
                }
            }
        }
        return this.sessionFactory;
    }

    /** Es un metodo <b>void</b> que se dedica a cerrar la sessionFactory */
    public void closeSessionFactory() {
        if(this.sessionFactory == null || this.sessionFactory.isClosed()) {
            return;
        }
        synchronized (ConfigProvider.class) {
            if (this.sessionFactory != null && !this.sessionFactory.isClosed()) {
                this.sessionFactory.close();
                this.sessionFactory = null;
            }
        }
    }

    /** Es un metodo <b>void</b> que se dedica a crear la sessionFactory */
    private void createSessionFactory() {
        Configuration config = new Configuration()
                .addAnnotatedClass(com.poo.refaccionaria.models.UserModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.AdminModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.ProductModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.ProviderModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.LocationModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.ProductInventoryModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.SalesModel.class)
                .addAnnotatedClass(com.poo.refaccionaria.models.SalesProductsModel.class);
        this.sessionFactory = config.buildSessionFactory();
    }

}
