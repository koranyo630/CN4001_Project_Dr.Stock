# Dr. Stock

A simple Java Swing app for managing stock at Rabab Habib Pharmacy. Staff can check and sell medicines, review expiry dates, and see low stock. The owner can add medicines, change prices, view the report, unlock accounts, and create assistant accounts.

## Run the app

```text
javac *.java
java Main
```

The app opens a graphical login window. On the first run, create the owner account. If `medicines.csv` does not exist, the app loads sample medicines. Data is saved in `medicines.csv` and `users.csv` in the current folder.

## Features

- Login allows three attempts. Three incorrect passwords lock that account.
- Assistants can check stock, sell medicines, view expiry dates, and see low stock.
- Owners also manage medicines, view sales and stock value, unlock locked accounts, and create assistants.
- Expired medicines cannot be sold. Selling updates the saved stock quantity.
- Dropdowns are used for existing medicines, accounts, quantities, and date choices.

## Data files

- `medicines.csv`: `name,quantity,price,expiryMonth,expiryYear`
- `users.csv`: `username,salt,hash,role,failedAttempts,locked`

Passwords are stored as salted SHA-256 hashes, not plain text. A strong password must have at least 8 characters, including an uppercase letter, a lowercase letter, and a digit.

## Notes

- The sales total lasts for the current run only.
- Money uses `double`; this is suitable for the project but larger systems should use integer piastres.
- The app is designed for one user at a time.
- Delete both CSV files to reset the data. The next run will create sample stock and ask you to create a new owner account.
