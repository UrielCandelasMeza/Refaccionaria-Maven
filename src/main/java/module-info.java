module com.poo.refaccionaria {
  requires transitive javafx.controls;
  requires javafx.fxml;
  requires org.xerial.sqlitejdbc;
  requires jakarta.persistence;
  requires org.hibernate.orm.core;
  requires org.kordamp.ikonli.javafx;
  requires org.kordamp.ikonli.materialdesign2;
  requires com.github.librepdf.openpdf;
  requires java.desktop;

  opens com.poo.refaccionaria to javafx.fxml;
  opens com.poo.refaccionaria.controllers to javafx.fxml;
  opens com.poo.refaccionaria.models to org.hibernate.orm.core;
  opens com.poo.refaccionaria.models.id to org.hibernate.orm.core;
  exports com.poo.refaccionaria;
}
