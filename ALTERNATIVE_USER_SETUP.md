# Alternative: Setup New MySQL User

Αν το root password δεν δουλεύει, δημιούργησε νέο user:

## Στο MySQL Workbench:

```sql
-- Δημιούργησε τη βάση
CREATE DATABASE IF NOT EXISTS urbanplanningingreecedb;

-- Δημιούργησε νέο user
CREATE USER 'user8'@'%' IDENTIFIED BY '12345';

-- Δώσε privileges
GRANT ALL PRIVILEGES ON urbanplanningingreecedb.* TO 'user8'@'%';

-- Εφαρμογή αλλαγών
FLUSH PRIVILEGES;
```

## Άλλαξε το application-dev.properties:

```properties
spring.datasource.username=user8
spring.datasource.password=12345
```

## Restart την εφαρμογή
