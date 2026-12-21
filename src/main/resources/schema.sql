CREATE TABLE IF NOT EXISTS tecnologias (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL,
  descripcion VARCHAR(90) NOT NULL,
  CONSTRAINT uk_tecnologias_nombre UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS capacidad_tecnologias (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  id_capacidad BIGINT NOT NULL,
  id_tecnologia BIGINT NOT NULL,
  CONSTRAINT uk_capacidad_tecnologia UNIQUE (id_capacidad, id_tecnologia),
  CONSTRAINT fk_ct_tecnologia FOREIGN KEY (id_tecnologia) REFERENCES tecnologias(id),
  INDEX idx_ct_capacidad (id_capacidad)
);
