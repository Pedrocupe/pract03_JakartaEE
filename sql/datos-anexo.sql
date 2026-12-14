-- Datos de prueba del Anexo del plan de pruebas, para la base de datos de la aplicacion (uchoteles).
-- Se ejecuta en MySQL Workbench despues de desplegar el EAR (que crea las tablas).
-- Se puede volver a ejecutar cuando se quiera: borra los datos y los carga de nuevo.
-- IMPORTANTE: despues de ejecutarlo hay que redesplegar la aplicacion (mvn glassfish:redeploy en
-- UCHotelesEAR), porque Glassfish guarda en memoria los datos que ya habia leido.

USE uchoteles;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE LINEAS;
TRUNCATE TABLE RESERVAS;
TRUNCATE TABLE HABITACIONES;
TRUNCATE TABLE HOTELES;
TRUNCATE TABLE CLIENTES;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO HOTELES (ID, NOMBRE, DIREC, LOCALID, CATEG) VALUES
(1, 'Hotel Sardinero', 'Paseo Maritimo 1', 'Santander', 'STARS_4'),
(2, 'Hotel Centro', 'Calle Mayor 5', 'Madrid', 'STARS_3'),
(3, 'Hotel Laredo Playa', 'Avenida del Mar 3', 'Laredo', 'STARS_3');

INSERT INTO HABITACIONES (ID, TIPO, PRECIO, DISPONIB, Hotel_FK) VALUES
(1, 'INDIVIDUAL', 60, 5, 1),
(2, 'DOBLE', 90, 10, 1),
(3, 'SUITE', 200, 2, 1),
(4, 'DOBLE', 80, 3, 2),
(5, 'DOBLE', 70, 8, 3);

INSERT INTO CLIENTES (DNI, NOMBRE, APE1, APE2, EMAIL) VALUES
('11111111H', 'Ana', 'Lopez', 'Perez', 'ana@correo.es'),
('22222222J', 'Luis', 'Gomez', 'Ruiz', 'luis@correo.es'),
('33333333P', 'Marta', 'Diaz', 'Sanz', 'marta@correo.es'),
('44444444A', 'Pablo', 'Mora', 'Vega', 'pablo@correo.es');

INSERT INTO RESERVAS (ID, FENTRADA, FSALIDA, IMPORTE, Hotel_FK, Cliente_FK, NUMTARJ, CVC, MESCAD, ANHOCAD, TIPOTARJ) VALUES
(1, '2027-03-20', '2027-03-22', 600, 1, '11111111H', '4111111111111111', '123', 12, 2030, 'VISA'),
(2, '2027-03-10', '2027-03-14', 3040, 1, '22222222J', '4111111111111111', '123', 12, 2030, 'VISA'),
(3, '2027-03-12', '2027-03-16', 1080, 1, '33333333P', '4111111111111111', '123', 12, 2030, 'VISA'),
(4, '2027-03-05', '2027-03-08', 720, 2, '44444444A', '4111111111111111', '123', 12, 2030, 'VISA');

INSERT INTO LINEAS (ID, NUMHAB, Habitacion_FK, Reserva_FK) VALUES
(1, 5, 1, 1),
(2, 4, 2, 2),
(3, 2, 3, 2),
(4, 3, 2, 3),
(5, 3, 4, 4);
