# Blood Donation Management (Java Swing)

Donor, patient and donation records with local staff accounts.
Requires JDK 8 or newer (tested with JDK 21 on Linux).

## Run (Windows PowerShell)

Run these from the project folder (the one holding this file), because records are read from `.\data`.

```powershell
cd C:\path\to\BloodDonation
javac -version
javac -encoding UTF-8 -d out "@sources.txt"
java -cp out com.blood.Main
```

Clean rebuild:

```powershell
if (Test-Path out) { Remove-Item -Recurse -Force out }
javac -encoding UTF-8 -d out "@sources.txt"
java -cp out com.blood.Main
```

Back up the data before a demonstration:

```powershell
Copy-Item -Recurse data ("data-backup-" + (Get-Date -Format yyyyMMdd-HHmm))
```

## Using it

1. On first start, create an account, then log in.
2. Switch pages with the sidebar or the **Forms** menu (Ctrl+1, Ctrl+2, Ctrl+3).
3. Select a table row to update or delete it.
4. Log out from the sidebar or the **Account** menu.

## Data files

| File | Contents |
|---|---|
| `data/donors.dat` | Donors |
| `data/patients.dat` | Patients |
| `data/donations.dat` | Donations (linked by donor ID and patient ID) |
| `data/accounts.dat` | Usernames with salted PBKDF2-HMAC-SHA256 hashes |

## Limits

This is a demonstration and coursework project. It is **not ready for real patient data** without a
separate privacy and security review.

- Record files are not encrypted; anyone with access to the folder can read them.
- Anyone who can open the app can create an account. There are no roles, approval step,
  password reset, lockout or audit log.
- Run one copy at a time; two copies sharing a folder can overwrite each other's changes.
- Eligibility rules are simplified and are not medical guidance.
