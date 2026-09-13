# Database Setup για Urban Planning in Greece

## Option 1: MySQL Database (Production)

### Βήμα 1: Δημιουργία Database

Άνοιξε MySQL Workbench (port 3307) και εκτέλεσε:

```sql
CREATE DATABASE IF NOT EXISTS urbanplanningdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON urbanplanningdb.* TO 'user8'@'%';
FLUSH PRIVILEGES;
```

Ή εκτέλεσε το αρχείο `create_urbanplanningdb.sql`:

```bash
mysql -u root -p -h localhost -P 3307 < create_urbanplanningdb.sql
```

### Βήμα 2: Ελέγχος Connection

Το `application-dev.properties` έχει ήδη τις σωστές ρυθμίσεις:
- Host: localhost
- Port: 3307
- Database: urbanplanningdb
- Username: user8
- Password: 12345

## Option 2: H2 Database (Development - Quick Start)

Αν προτιμάς H2 για development, άλλαξε το `application-dev.properties`:

1. Comment τις MySQL γραμμές (γραμμές 2-5)
2. Uncomment τις H2 γραμμές (γραμμές 8-13)

Η H2 database θα δημιουργηθεί αυτόματα όταν τρέξεις την εφαρμογή.

## Τι θα γίνει με τα tables;

Με `spring.jpa.hibernate.ddl-auto=update`, το Hibernate θα δημιουργήσει αυτόματα τα tables:
- `cities`
- `buildings`
- `architectural_styles`
- `locations`
- `architects`
- `building_photos`
- `stored_files`

Δεν χρειάζεται manual creation των tables!

