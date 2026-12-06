CREATE TABLE units (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    name   VARCHAR(50) NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    CONSTRAINT pk_units PRIMARY KEY (id),
    CONSTRAINT uk_units_name UNIQUE (name),
    CONSTRAINT uk_units_symbol UNIQUE (symbol)
) ENGINE = InnoDB;

INSERT INTO units (name, symbol) VALUES
    ('piece', 'pc'),
    ('kilogram', 'kg'),
    ('gram', 'g'),
    ('litre', 'l'),
    ('millilitre', 'ml'),
    ('metre', 'm'),
    ('centimetre', 'cm'),
    ('dozen', 'dz'),
    ('box', 'box'),
    ('pack', 'pack');

CREATE TABLE categories (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    organization_id BIGINT       NOT NULL,
    name            VARCHAR(100) NOT NULL,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT fk_categories_org FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT uk_categories_org_name UNIQUE (organization_id, name),
    CONSTRAINT uk_categories_id_org UNIQUE (id, organization_id)
) ENGINE = InnoDB;

CREATE TABLE products (
    id              BIGINT         NOT NULL AUTO_INCREMENT,
    organization_id BIGINT         NOT NULL,
    sku             VARCHAR(50)    NOT NULL,
    name            VARCHAR(200)   NOT NULL,
    category_id     BIGINT         NULL,
    unit_id         BIGINT         NOT NULL,
    price           DECIMAL(19, 4) NOT NULL,
    status          VARCHAR(20)    NOT NULL,
    created_at      DATETIME(6)    NOT NULL,
    updated_at      DATETIME(6)    NOT NULL,
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT fk_products_org FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_products_unit FOREIGN KEY (unit_id) REFERENCES units (id),
    CONSTRAINT uk_products_org_sku UNIQUE (organization_id, sku),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id, organization_id) REFERENCES categories (id, organization_id),
    CONSTRAINT chk_products_price CHECK (price >= 0),
    CONSTRAINT chk_products_status CHECK (status IN ('ACTIVE', 'ARCHIVED'))
) ENGINE = InnoDB;

CREATE INDEX idx_products_org_name ON products (organization_id, name);
