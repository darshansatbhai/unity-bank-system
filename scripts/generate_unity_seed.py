"""
generate_unity_seed.py
Generates an idempotent, repeatable SQL seed file: database_unity_seed_500.sql
Strictly follows the Unity Bank Academic Digital Banking Prototype Blueprint:
- Exactly 500 customers (300 SAVINGS, 100 CURRENT, 75 SALARY, 25 SENIOR_SAVINGS)
- Exact KYC distribution: 400 VERIFIED, 60 PENDING, 25 REJECTED, 15 UNDER_REVIEW
- Exactly 5,000 total transactions (balanced with account balances, spread across 6 months)
- Branches, cards (+ simulated card txns), FD/RD deposits, documents, notifications,
  complaints, loans, 10 legal documents, and 12 policies.
- Demo identities: admin@unitybank.demo, manager@unitybank.demo, customer@unitybank.demo
"""
import random
from datetime import datetime, timedelta

RNG = random.Random(20261225)

HASH_ADMIN = "$2a$10$a4aVuziLTkRXfBpjmrrx9unk8oxODhLyBL.i0fgwBDkyUwKZOJwRi"
HASH_MANAGER = "$2a$10$i.4AxYdOnJSEDq9nkGH0.eRz0rekYhemcC832/Ycx3reDndYKx1lq"
HASH_CUSTOMER = "$2a$10$3ox6f14dsoGBNOqdpcx7Ve/G6oqcPGd1q2t7GA08.E6vh9RkqUAsG"
HASH_PIN = "$2a$10$aVKbMSAv3bPWmz9VY5EFE.YBqBz2LTKz6bSbxR/dNNZXOnmfTzz8C"

FIRST_NAMES = [
    "Aarav", "Vivaan", "Aditya", "Vihaan", "Arjun", "Reyansh", "Mohammed", "Sai",
    "Arnav", "Ayaan", "Krishna", "Ishaan", "Shaurya", "Atharva", "Kabir", "Rohan",
    "Ananya", "Diya", "Aadhya", "Saanvi", "Pari", "Myra", "Aarohi", "Riya",
    "Meera", "Sneha", "Kavya", "Ishita", "Neha", "Pooja", "Shreya", "Tanvi",
    "Siddharth", "Karan", "Vikram", "Nikhil", "Pranav", "Harsh", "Dev", "Yash",
    "Nandini", "Divya", "Aditi", "Aishwarya", "Kritika", "Bhavna", "Gauri", "Sakshi",
    "Rajesh", "Suresh", "Mahesh", "Ramesh", "Sunita", "Anita", "Kavita", "Rekha",
]
LAST_NAMES = [
    "Sharma", "Patel", "Verma", "Singh", "Kumar", "Gupta", "Mehta", "Nair",
    "Reddy", "Iyer", "Joshi", "Kulkarni", "Deshmukh", "Banerjee", "Chatterjee",
    "Mukherjee", "Bhat", "Rao", "Pillai", "Menon", "Choudhary", "Agarwal",
    "Kapoor", "Malhotra", "Khanna", "Srivastava", "Mishra", "Tiwari", "Pandey", "Shah",
]
CITIES = [
    ("Mumbai", "Maharashtra", "UB001"),
    ("Bengaluru", "Karnataka", "UB002"),
    ("Pune", "Maharashtra", "UB003"),
    ("New Delhi", "Delhi", "UB004"),
    ("Ahmedabad", "Gujarat", "UB005"),
    ("Chennai", "Tamil Nadu", "UB006"),
]
MERCHANTS = [
    ("FreshMart Demo Groceries", "Groceries"),
    ("Metro Fuel Station (Demo)", "Fuel"),
    ("Campus Books & Tech", "Education"),
    ("CityCare Pharmacy (Demo)", "Healthcare"),
    ("CloudStream Subscription", "Utilities"),
    ("RailPass Demo Travel", "Travel"),
    ("Urban Dine Cafe (Demo)", "Dining"),
    ("ElectroHub Demo Store", "Shopping"),
]

LEGAL_DOCS = [
    ("terms-conditions", "UB-LEG-001", "Terms & Conditions"),
    ("customer-relationship-agreement", "UB-LEG-002", "Customer Relationship Agreement"),
    ("account-opening-agreement", "UB-LEG-003", "Account Opening Agreement"),
    ("electronic-banking-agreement", "UB-LEG-004", "Electronic Banking Agreement"),
    ("fund-transfer-agreement", "UB-LEG-005", "Fund Transfer Agreement"),
    ("debit-card-agreement", "UB-LEG-006", "Debit Card Agreement"),
    ("loan-agreement", "UB-LEG-007", "Loan Agreement"),
    ("dispute-resolution", "UB-LEG-008", "Dispute Resolution"),
    ("grievance-redressal", "UB-LEG-009", "Grievance Redressal"),
    ("regulatory-disclaimer", "UB-LEG-010", "Regulatory Disclaimer"),
]

POLICIES = [
    ("privacy-policy", "UB-POL-001", "Privacy Policy"),
    ("data-protection-policy", "UB-POL-002", "Data Protection Policy"),
    ("cookie-policy", "UB-POL-003", "Cookie Policy"),
    ("kyc-policy", "UB-POL-004", "KYC Policy"),
    ("aml-policy", "UB-POL-005", "Anti-Money Laundering (AML) Policy"),
    ("transaction-policy", "UB-POL-006", "Transaction Policy"),
    ("debit-card-policy", "UB-POL-007", "Debit Card Policy"),
    ("interest-rate-policy", "UB-POL-008", "Interest Rate Policy"),
    ("account-closure-policy", "UB-POL-009", "Account Closure Policy"),
    ("refund-policy", "UB-POL-010", "Refund Policy"),
    ("security-policy", "UB-POL-011", "Security Policy"),
    ("grievance-redressal-policy", "UB-POL-012", "Grievance Redressal Policy"),
]


def esc(s: str) -> str:
    return s.replace("\\", "\\\\").replace("'", "''")


def legal_body(title: str, ref: str) -> str:
    return (
        f"[ACADEMIC PROTOTYPE NOTICE — NOT A REAL BANK AGREEMENT]\n\n"
        f"Document: {title} ({ref})\n"
        f"Institution: Unity Bank (Fictional Indian Private Banking Concept)\n\n"
        f"1. Scope & Purpose\n"
        f"This {title.lower()} governs simulated interactions within the Unity Bank academic digital banking prototype. "
        f"All balances, transfers, cards, deposits, and documents are strictly synthetic demonstration data.\n\n"
        f"2. Role Separation & Security\n"
        f"Customer, Manager, and Administrator portals remain strictly separated with server-side session checks, "
        f"BCrypt credential hashing, CSRF tokens, and atomic JDBC transaction boundaries.\n\n"
        f"3. Simulated Financial Operations\n"
        f"No real currency, RBI banking rail, UPI network, card network, or external credit bureau is connected. "
        f"Generated PDFs carry a DEMO / NOT VALID watermark.\n\n"
        f"4. Prototype Disclaimer\n"
        f"This material is provided solely as sample documentation for an academic major project demonstration "
        f"and does not constitute legal advice or regulatory approval."
    )


def policy_body(title: str, ref: str) -> str:
    return (
        f"[SAMPLE ACADEMIC POLICY — FOR DEMONSTRATION ONLY]\n\n"
        f"Policy: {title} ({ref})\n"
        f"Entity: Unity Bank (Fictional Digital Banking Prototype)\n\n"
        f"1. Policy Objective\n"
        f"Defines internal operational standards for the simulated {title.lower()} module inside Unity Bank. "
        f"Maintained in the database so authorized administrators may revise versions and effective dates.\n\n"
        f"2. Data Safety & Synthetic Records\n"
        f"Unity Bank prohibits storing real Aadhaar, PAN, CVV, live bank account numbers, or payment credentials. "
        f"All seeded profiles use clearly marked fictional identifiers (CUS100xxx, UBDEMO100xxx, .demo emails).\n\n"
        f"3. Monitoring & Auditability\n"
        f"Administrative decisions (account approvals, KYC reviews, card blocks, limit changes, and content edits) "
        f"are recorded in the admin_activity_logs audit table with timestamps and IP addresses.\n\n"
        f"4. Review Cycle\n"
        f"This academic sample policy is reviewed annually within the scope of project coursework."
    )


def main():
    lines = []
    lines.append("-- =====================================================================")
    lines.append("-- UNITY BANK — Repeatable Synthetic Seed (500 customers, 5,000 txns)")
    lines.append("-- Safe to rerun: guarded by existence checks / INSERT IGNORE.")
    lines.append("-- =====================================================================")
    lines.append("USE bank_management_system;")
    lines.append("SET FOREIGN_KEY_CHECKS = 1;")

    # 1. Admin & Manager identities (update existing admin email cleanly, insert manager)
    lines.append(
        f"UPDATE admin SET email='admin@unitybank.demo', full_name='Unity Bank Administrator', "
        f"role='ADMIN' WHERE username='admin';"
    )
    lines.append(
        f"INSERT IGNORE INTO admin (username, full_name, email, role, password_hash) VALUES "
        f"('manager', 'Unity Branch Manager', 'manager@unitybank.demo', 'MANAGER', '{HASH_MANAGER}');"
    )

    # 2. Branches (6 fictional branches)
    branches = [
        ("UB001", "Mumbai Fort Headquarters", "Mumbai", "Maharashtra", "14 Horniman Circle, Fort, Mumbai 400001", "UNBD0000001", "1800-000-0101", "Mon–Sat, 09:30–16:30"),
        ("UB002", "Bengaluru MG Road", "Bengaluru", "Karnataka", "88 Mahatma Gandhi Road, Bengaluru 560001", "UNBD0000002", "1800-000-0102", "Mon–Sat, 09:30–16:30"),
        ("UB003", "Pune Baner Wealth Centre", "Pune", "Maharashtra", "22 Baner High Street, Pune 411045", "UNBD0000003", "1800-000-0103", "Mon–Sat, 09:30–16:30"),
        ("UB004", "New Delhi Connaught Place", "New Delhi", "Delhi", "Block B-19, Inner Circle, New Delhi 110001", "UNBD0000004", "1800-000-0104", "Mon–Sat, 09:30–16:30"),
        ("UB005", "Ahmedabad SG Highway", "Ahmedabad", "Gujarat", "401 Mondeal Square, SG Highway, Ahmedabad 380015", "UNBD0000005", "1800-000-0105", "Mon–Sat, 09:30–16:30"),
        ("UB006", "Chennai Anna Salai", "Chennai", "Tamil Nadu", "56 Anna Salai, Teynampet, Chennai 600018", "UNBD0000006", "1800-000-0106", "Mon–Sat, 09:30–16:30"),
    ]
    for b in branches:
        vals = ", ".join(f"'{esc(x)}'" for x in b)
        lines.append(f"INSERT IGNORE INTO branches (branch_code, branch_name, city, state, address, ifsc_demo, phone, hours) VALUES ({vals});")

    # 3. Legal Documents (10) & Policies (12)
    for slug, ref, title in LEGAL_DOCS:
        body = esc(legal_body(title, ref))
        lines.append(
            f"INSERT IGNORE INTO legal_documents (slug, ref_no, title, version, effective_date, updated_date, content) "
            f"VALUES ('{slug}', '{ref}', '{esc(title)}', '1.0', '2026-01-01', '2026-12-01', '{body}');"
        )
    for slug, ref, title in POLICIES:
        body = esc(policy_body(title, ref))
        lines.append(
            f"INSERT IGNORE INTO policies (slug, ref_no, title, version, effective_date, updated_date, content) "
            f"VALUES ('{slug}', '{ref}', '{esc(title)}', '1.0', '2026-01-01', '2026-12-01', '{body}');"
        )

    # 4. Seed 497 new customers (IDs 4..500 -> total 500 customers including existing 1..3)
    #    user_id=4 is customer@unitybank.demo (SAVINGS)
    #    Exact primary account categories across all 500 users:
    #      Existing: 1=SAVINGS, 2=SAVINGS, 3=CURRENT  -> remaining: 298 SAVINGS, 99 CURRENT, 75 SALARY, 25 SENIOR_SAVINGS
    acct_types_pool = (
        ["SAVINGS"] * 297
        + ["CURRENT"] * 99
        + ["SALARY"] * 75
        + ["SENIOR_SAVINGS"] * 25
    )
    RNG.shuffle(acct_types_pool)
    acct_types_pool.insert(0, "SAVINGS")  # customer@unitybank.demo

    # Exact KYC distribution across all 500 users: 400 VERIFIED, 60 PENDING, 25 REJECTED, 15 UNDER_REVIEW
    kyc_pool = (
        ["VERIFIED"] * 400
        + ["PENDING"] * 60
        + ["REJECTED"] * 25
        + ["UNDER_REVIEW"] * 15
    )
    RNG.shuffle(kyc_pool)
    # Ensure Rahul (index 0) and customer@unitybank.demo (index 3) are VERIFIED without altering counts
    if kyc_pool[0] != "VERIFIED":
        swap0 = next(i for i in range(4, 500) if kyc_pool[i] == "VERIFIED")
        kyc_pool[0], kyc_pool[swap0] = kyc_pool[swap0], kyc_pool[0]
    if kyc_pool[3] != "VERIFIED":
        swap_idx = next(i for i in range(4, 500) if kyc_pool[i] == "VERIFIED")
        kyc_pool[3], kyc_pool[swap_idx] = kyc_pool[swap_idx], kyc_pool[3]

    now = datetime(2026, 12, 25, 16, 0, 0)
    rates = {"SAVINGS": 4.00, "CURRENT": 0.00, "SALARY": 3.50, "SENIOR_SAVINGS": 5.50}

    # Build user rows (4..500) + accounts (5..501)
    user_vals = []
    acct_vals = []
    acct_meta = {}  # acct_id -> (user_id, acct_num, acct_type, balance, opened_dt)

    for idx in range(497):
        uid = 4 + idx
        cus_code = f"CUS{100000 + uid}"
        if uid == 4:
            full_name = "Aarav Deshmukh"
            email = "customer@unitybank.demo"
            mobile = "9000100004"
            city, state, branch = CITIES[0]
            dob = "1996-08-18"
            opened_dt = now - timedelta(days=120)
        else:
            fn = FIRST_NAMES[idx % len(FIRST_NAMES)]
            ln = LAST_NAMES[(idx * 7 + idx // len(FIRST_NAMES)) % len(LAST_NAMES)]
            full_name = f"{fn} {ln}"
            email = f"demo.{uid}@unitybank.demo"
            mobile = f"90001{uid:05d}"
            city, state, branch = CITIES[uid % len(CITIES)]
            at = acct_types_pool[idx]
            year = RNG.randint(1952, 1964) if at == "SENIOR_SAVINGS" else RNG.randint(1975, 2004)
            dob = f"{year}-{RNG.randint(1,12):02d}-{RNG.randint(1,28):02d}"
            days_ago = RNG.randint(10, 175)
            opened_dt = now - timedelta(days=days_ago)

        city, state, branch = CITIES[0] if uid == 4 else CITIES[uid % len(CITIES)]
        addr = f"{RNG.randint(10, 290)} Demo Residency, {city}, {state}"
        created_ts = opened_dt.strftime("%Y-%m-%d %H:%M:%S")
        user_vals.append(
            f"({uid}, '{cus_code}', '{esc(full_name)}', '{email}', '{mobile}', "
            f"'{HASH_CUSTOMER}', '{HASH_PIN}', '{esc(addr)}', '{dob}', 'ACTIVE', '{created_ts}')"
        )

        aid = 5 + idx
        anum = f"UBDEMO{100000 + uid}"
        atype = acct_types_pool[idx]
        rate = rates[atype]
        acct_status = "ACTIVE" if (uid <= 475 or uid == 4) else ("FROZEN" if uid <= 490 else "PENDING")
        acct_meta[aid] = {
            "user_id": uid,
            "num": anum,
            "type": atype,
            "rate": rate,
            "branch": branch,
            "status": acct_status,
            "opened": opened_dt,
            "name": full_name,
        }

    lines.append("-- Insert customers 4..500 (idempotent)")
    for chunk_start in range(0, len(user_vals), 100):
        chunk = ",\n".join(user_vals[chunk_start:chunk_start + 100])
        lines.append(
            "INSERT IGNORE INTO users (user_id, customer_code, full_name, email, mobile, "
            "password_hash, transaction_pin_hash, address, date_of_birth, status, created_at) VALUES\n"
            + chunk + ";"
        )

    # Generate EXACTLY 4,992 synthetic transactions (existing 8 + 4,992 = 5,000!)
    # Every account starts with an Opening Deposit, then random deposits/withdrawals
    # keeping balances >= 5000.00 (no negative balances ever!).
    balances = {}
    txn_vals = []
    txn_seq = 100

    # Existing accounts keep their exact balances (1..4); new accounts 5..501 get opening deposits
    for aid in range(5, 502):
        meta = acct_meta[aid]
        if meta["status"] == "PENDING":
            balances[aid] = 0.00
            continue
        opening = float(RNG.choice([15000, 25000, 35000, 50000, 75000, 95000, 120000, 150000]))
        balances[aid] = opening
        txn_seq += 1
        ref = f"UBTXN{txn_seq:07d}"
        tdate = meta["opened"].strftime("%Y-%m-%d %H:%M:%S")
        txn_vals.append(
            f"('{ref}', {aid}, NULL, 'DEPOSIT', {opening:.2f}, {opening:.2f}, 'Opening DEMO deposit', '{tdate}')"
        )

    active_aids = [aid for aid in range(5, 502) if acct_meta[aid]["status"] != "PENDING"]
    target_new_txns = 4992

    # Ensure recent 7-day activity looks healthy and realistic on charts
    recent_needed = 42
    while len(txn_vals) < target_new_txns:
        aid = RNG.choice(active_aids)
        meta = acct_meta[aid]
        remaining = target_new_txns - len(txn_vals)
        is_recent = len(txn_vals) >= (target_new_txns - recent_needed)

        if is_recent:
            days_back = RNG.randint(0, 6)
            tdate_dt = now - timedelta(days=days_back, hours=RNG.randint(0, 14), minutes=RNG.randint(0, 59))
        else:
            max_days = max(1, (now - meta["opened"]).days)
            days_back = RNG.randint(0, max_days)
            tdate_dt = now - timedelta(days=days_back, hours=RNG.randint(0, 14), minutes=RNG.randint(0, 59))

        tdate = tdate_dt.strftime("%Y-%m-%d %H:%M:%S")
        roll = RNG.random()

        if roll < 0.30 and remaining >= 2 and balances[aid] >= 12000:
            # Paired atomic simulated transfer (2 rows, same ref)
            other = RNG.choice(active_aids)
            while other == aid:
                other = RNG.choice(active_aids)
            amt = float(RNG.choice([500, 1000, 1500, 2000, 2500, 3500, 5000, 7500]))
            balances[aid] = round(balances[aid] - amt, 2)
            balances[other] = round(balances[other] + amt, 2)
            txn_seq += 1
            ref = f"UBTXN{txn_seq:07d}"
            txn_vals.append(
                f"('{ref}', {aid}, {other}, 'TRANSFER_DEBIT', {amt:.2f}, {balances[aid]:.2f}, 'SIMULATED transfer to {acct_meta[other]['num']}', '{tdate}')"
            )
            txn_vals.append(
                f"('{ref}', {other}, {aid}, 'TRANSFER_CREDIT', {amt:.2f}, {balances[other]:.2f}, 'SIMULATED transfer from {meta['num']}', '{tdate}')"
            )
        elif roll < 0.65:
            amt = float(RNG.choice([1000, 2500, 5000, 8000, 12000, 18000, 25000, 40000]))
            balances[aid] = round(balances[aid] + amt, 2)
            txn_seq += 1
            ref = f"UBTXN{txn_seq:07d}"
            desc = RNG.choice(["DEMO salary credit", "DEMO UPI simulated credit", "DEMO cash deposit", "DEMO interest credit"])
            txn_vals.append(
                f"('{ref}', {aid}, NULL, 'DEPOSIT', {amt:.2f}, {balances[aid]:.2f}, '{desc}', '{tdate}')"
            )
        else:
            if balances[aid] < 6000:
                continue
            amt = float(RNG.choice([500, 1000, 1500, 2000, 3000, 4500]))
            balances[aid] = round(balances[aid] - amt, 2)
            txn_seq += 1
            ref = f"UBTXN{txn_seq:07d}"
            desc = RNG.choice(["DEMO ATM withdrawal", "DEMO utility bill", "DEMO merchant debit", "DEMO cash withdrawal"])
            txn_vals.append(
                f"('{ref}', {aid}, NULL, 'WITHDRAWAL', {amt:.2f}, {balances[aid]:.2f}, '{desc}', '{tdate}')"
            )

    # Now write accounts with their exact final balances!
    for aid in range(5, 502):
        meta = acct_meta[aid]
        od = meta["opened"].strftime("%Y-%m-%d")
        ct = meta["opened"].strftime("%Y-%m-%d %H:%M:%S")
        acct_vals.append(
            f"({aid}, '{meta['num']}', {meta['user_id']}, '{meta['type']}', {balances[aid]:.2f}, "
            f"{meta['rate']:.2f}, '{meta['branch']}', '{meta['status']}', '{od}', TRUE, '{ct}')"
        )

    lines.append("-- Insert accounts 5..501 (exact final balances matching ledger)")
    for chunk_start in range(0, len(acct_vals), 100):
        chunk = ",\n".join(acct_vals[chunk_start:chunk_start + 100])
        lines.append(
            "INSERT IGNORE INTO accounts (account_id, account_number, user_id, account_type, "
            "balance, interest_rate, branch_code, status, opened_date, is_demo, created_at) VALUES\n"
            + chunk + ";"
        )

    # Only seed bulk transactions if we currently have < 100 rows (keeps script idempotent on rerun!)
    lines.append("-- Insert 4,992 synthetic transactions (total = 5,000) if not already seeded")
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_txns_once;")
    lines.append("DELIMITER $$")
    lines.append("CREATE PROCEDURE seed_unity_txns_once()")
    lines.append("BEGIN")
    lines.append("  IF (SELECT COUNT(*) FROM transactions) < 100 THEN")
    for chunk_start in range(0, len(txn_vals), 250):
        chunk = ",\n".join(txn_vals[chunk_start:chunk_start + 250])
        lines.append(
            "    INSERT IGNORE INTO transactions (reference_number, account_id, related_account_id, "
            "transaction_type, amount, balance_after, description, transaction_date) VALUES\n"
            + chunk + ";"
        )
    lines.append("  END IF;")
    lines.append("END$$")
    lines.append("DELIMITER ;")
    lines.append("CALL seed_unity_txns_once();")
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_txns_once;")

    # 5. KYC Records for all 500 users (exact 400/60/25/15 distribution)
    kyc_vals = []
    doc_types = ["DEMO_NATIONAL_ID", "DEMO_TAX_CARD", "DEMO_PASSPORT", "DEMO_ADDRESS_PROOF"]
    for uid in range(1, 501):
        status = kyc_pool[uid - 1]
        dtype = doc_types[uid % len(doc_types)]
        dref = f"DEMO-ID-{100000 + uid}"
        rem = {
            "VERIFIED": "Synthetic KYC verified for demo.",
            "PENDING": "Awaiting simulated KYC review.",
            "REJECTED": "Demo placeholder image unclear — please resubmit.",
            "UNDER_REVIEW": "Assigned to Unity branch manager for verification.",
        }[status]
        rev_by = "1" if status in ("VERIFIED", "REJECTED") else "NULL"
        rev_at = "NOW()" if status in ("VERIFIED", "REJECTED") else "NULL"
        kyc_vals.append(f"({uid}, '{dtype}', '{dref}', '{status}', '{rem}', {rev_by}, {rev_at})")

    for chunk_start in range(0, len(kyc_vals), 100):
        chunk = ",\n".join(kyc_vals[chunk_start:chunk_start + 100])
        lines.append(
            "INSERT IGNORE INTO kyc_records (user_id, doc_type, doc_ref_demo, status, remarks, reviewed_by, reviewed_at) VALUES\n"
            + chunk + ";"
        )

    # 6. Cards (220 fictional masked debit/credit cards, including cards for Rahul #1 and Demo Customer #4!)
    card_vals = []
    card_txns = []
    card_id = 1
    for uid in range(1, 221):
        aid = 1 if uid == 1 else (2 if uid == 2 else (3 if uid == 3 else uid + 1))
        name = acct_meta[aid]["name"] if aid in acct_meta else (
            "Rahul Sharma" if uid == 1 else ("Priya Patel" if uid == 2 else "Amit Verma")
        )
        ctype = "DEBIT" if uid % 3 != 0 else "CREDIT"
        net = ["VISA_DEMO", "RUPAY_DEMO", "MASTERCARD_DEMO"][uid % 3]
        last4 = f"{1000 + uid:04d}"
        prefix = "4532" if net == "VISA_DEMO" else ("6521" if net == "RUPAY_DEMO" else "5201")
        masked = f"{prefix}-XXXX-XXXX-{last4}"
        clim = 100000.00 if ctype == "CREDIT" else 0.00
        dlim = 50000.00 if ctype == "CREDIT" else 25000.00
        cstatus = "ACTIVE" if uid <= 190 else ("BLOCKED" if uid <= 205 else "PENDING")
        exp = f"{(uid % 12) + 1:02d}/{29 + (uid % 3)}"
        card_vals.append(
            f"({card_id}, 'UBC-{card_id:05d}', {uid}, {aid}, '{ctype}', '{net}', '{masked}', "
            f"'{esc(name)}', '{exp}', {clim:.2f}, {dlim:.2f}, '{cstatus}')"
        )
        if uid <= 60:
            for j in range(3):
                m, cat = MERCHANTS[(uid + j) % len(MERCHANTS)]
                amt = float(RNG.choice([299, 649, 1250, 2100, 3499, 4800]))
                card_txns.append(f"({card_id}, '{m}', '{cat}', {amt:.2f}, 'SIMULATED_OK')")
        card_id += 1

    # Give Demo Customer #4 a Credit Card too!
    card_vals.append(
        f"({card_id}, 'UBC-{card_id:05d}', 4, 5, 'CREDIT', 'VISA_DEMO', '4532-XXXX-XXXX-9004', "
        f"'Aarav Deshmukh', '08/30', 150000.00, 60000.00, 'ACTIVE')"
    )
    for j in range(3):
        m, cat = MERCHANTS[j]
        card_txns.append(f"({card_id}, '{m}', '{cat}', {(950 + j * 450):.2f}, 'SIMULATED_OK')")

    for chunk_start in range(0, len(card_vals), 100):
        chunk = ",\n".join(card_vals[chunk_start:chunk_start + 100])
        lines.append(
            "INSERT IGNORE INTO cards (card_id, card_ref, user_id, account_id, card_type, network, "
            "card_number_masked, holder_name, expiry_mm_yy, credit_limit, daily_limit, status) VALUES\n"
            + chunk + ";"
        )
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_ctxns_once;")
    lines.append("DELIMITER $$")
    lines.append("CREATE PROCEDURE seed_unity_ctxns_once()")
    lines.append("BEGIN")
    lines.append("  IF (SELECT COUNT(*) FROM card_transactions) = 0 THEN")
    lines.append("    INSERT INTO card_transactions (card_id, merchant, category, amount, status) VALUES\n" + ",\n".join(card_txns) + ";")
    lines.append("  END IF;")
    lines.append("END$$")
    lines.append("DELIMITER ;")
    lines.append("CALL seed_unity_ctxns_once();")
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_ctxns_once;")

    # 7. Fixed & Recurring Deposits (120 rows, including FD+RD for Rahul #1 and Demo Customer #4)
    fd_vals = []
    for i in range(1, 121):
        uid = i if i <= 118 else (1 if i == 119 else 4)
        aid = 1 if uid == 1 else (2 if uid == 2 else (3 if uid == 3 else uid + 1))
        dtype = "FD" if i % 3 != 0 else "RD"
        months = RNG.choice([12, 24, 36, 60])
        rate = 7.25 if dtype == "FD" else 6.80
        principal = float(RNG.choice([25000, 50000, 100000, 150000])) if dtype == "FD" else 0.00
        monthly = 0.00 if dtype == "FD" else float(RNG.choice([2000, 3000, 5000, 10000]))
        if dtype == "FD":
            maturity = round(principal * (1 + (rate / 100.0) * (months / 12.0)), 2)
        else:
            total_dep = monthly * months
            maturity = round(total_dep + total_dep * (rate / 100.0) * ((months + 1) / 24.0), 2)
            principal = total_dep
        opened = (now - timedelta(days=RNG.randint(15, 160))).strftime("%Y-%m-%d")
        mat_date = (now + timedelta(days=months * 30 - 30)).strftime("%Y-%m-%d")
        st = "ACTIVE" if i <= 105 else "MATURED"
        fd_vals.append(
            f"('UBFD-{10000 + i}', {uid}, {aid}, '{dtype}', {principal:.2f}, {monthly:.2f}, "
            f"{rate:.2f}, {months}, {maturity:.2f}, '{st}', '{opened}', '{mat_date}')"
        )
    lines.append(
        "INSERT IGNORE INTO fixed_deposits (deposit_number, user_id, account_id, deposit_type, "
        "principal, monthly_amount, interest_rate, tenure_months, maturity_amount, status, opened_at, maturity_date) VALUES\n"
        + ",\n".join(fd_vals) + ";"
    )

    # 8. Extra Loans (58 more -> 60 total)
    loan_vals = []
    loan_types = [("PERSONAL", 10.50), ("HOME", 8.50), ("EDUCATION", 9.00), ("VEHICLE", 9.50)]
    purposes = ["Higher education tuition", "Residential home purchase", "Electric vehicle financing", "Home renovation & interiors", "Medical contingency reserve"]
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_loans_once;")
    lines.append("DELIMITER $$")
    lines.append("CREATE PROCEDURE seed_unity_loans_once()")
    lines.append("BEGIN")
    lines.append("  IF (SELECT COUNT(*) FROM loan_applications) < 10 THEN")
    for i in range(1, 59):
        uid = 4 + i
        aid = uid + 1
        lt, lrate = loan_types[i % 4]
        lamt = float(RNG.choice([50000, 100000, 200000, 350000, 750000, 1200000]))
        tenure = RNG.choice([12, 24, 36, 48, 60, 120])
        purpose = purposes[i % len(purposes)]
        st = "APPROVED" if i <= 32 else ("PENDING" if i <= 48 else "REJECTED")
        rem = "'Demo loan reviewed'" if st != "PENDING" else "NULL"
        pby = "1" if st != "PENDING" else "NULL"
        pat = "NOW()" if st != "PENDING" else "NULL"
        loan_vals.append(f"({uid}, {aid}, '{lt}', {lamt:.2f}, {tenure}, {lrate:.2f}, '{purpose}', '{st}', {rem}, {pby}, {pat})")
    lines.append(
        "    INSERT INTO loan_applications (user_id, account_id, loan_type, loan_amount, tenure_months, "
        "interest_rate, purpose, status, admin_remarks, processed_by, processed_at) VALUES\n"
        + ",\n".join(loan_vals) + ";"
    )
    lines.append("  END IF;")
    lines.append("END$$")
    lines.append("DELIMITER ;")
    lines.append("CALL seed_unity_loans_once();")
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_loans_once;")

    # 9. Documents (seed for users 1..60 -> rich document centre!)
    doc_vals = []
    d_seq = 1
    for uid in range(1, 61):
        aid = 1 if uid == 1 else (2 if uid == 2 else (3 if uid == 3 else uid + 1))
        for dtype, title, st in [
            ("ACCOUNT_OPENING_FORM", "Unity Bank Account Opening Form (DEMO)", "VERIFIED"),
            ("KYC_SUMMARY", "KYC Verification Summary (DEMO)", "VERIFIED" if kyc_pool[uid - 1] == "VERIFIED" else "PENDING"),
            ("PASSBOOK", "Digital Account Passbook (DEMO)", "ISSUED"),
            ("INTEREST_CERTIFICATE", "Annual Interest Certificate FY 2026 (DEMO)", "ISSUED"),
        ]:
            doc_vals.append(f"('UBDOC-{d_seq:05d}', {uid}, {aid}, '{dtype}', '{title}', '{st}', 'Auto-generated demo record')")
            d_seq += 1
    lines.append(
        "INSERT IGNORE INTO documents (doc_code, user_id, account_id, doc_type, title, status, remarks) VALUES\n"
        + ",\n".join(doc_vals) + ";"
    )

    # 10. Notifications (4 broadcast + targeted alerts for Rahul #1 and Demo #4)
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_notifs_once;")
    lines.append("DELIMITER $$")
    lines.append("CREATE PROCEDURE seed_unity_notifs_once()")
    lines.append("BEGIN")
    lines.append("  IF (SELECT COUNT(*) FROM notifications) = 0 THEN")
    lines.append("""    INSERT INTO notifications (user_id, title, message, category, is_read) VALUES
    (NULL, 'Welcome to Unity Bank Digital Prototype', 'Explore 500 synthetic demo profiles, simulated transfers, cards, fixed deposits, and watermarked PDF documents. Academic demo only.', 'ANNOUNCEMENT', FALSE),
    (NULL, 'Fixed Deposit Interest Revision (Demo)', 'Simulated FD rates are updated to 7.25% p.a. and RD rates to 6.80% p.a. for academic demonstration.', 'ANNOUNCEMENT', FALSE),
    (NULL, 'Security Reminder', 'Unity Bank never asks for your transaction PIN, Aadhaar, PAN, or real card CVV. Do not enter real banking details.', 'SECURITY', FALSE),
    (1, 'KYC Status Verified', 'Your demo KYC profile (DEMO-ID-100001) is verified. All banking modules are enabled.', 'ACCOUNT', FALSE),
    (4, 'Welcome Aarav Deshmukh', 'Your Savings account UBDEMO100004 and Debit/Credit demo cards are ready for exploration.', 'ACCOUNT', FALSE),
    (4, 'Simulated Card Alert', 'Recent demo spend of Rs. 950.00 recorded at FreshMart Demo Groceries.', 'TRANSACTION', FALSE);""")
    lines.append("  END IF;")
    lines.append("END$$")
    lines.append("DELIMITER ;")
    lines.append("CALL seed_unity_notifs_once();")
    lines.append("DROP PROCEDURE IF EXISTS seed_unity_notifs_once;")

    # 11. Complaints (40 demo grievance tickets)
    comp_vals = []
    cats = ["ACCOUNT", "TRANSACTION", "CARD", "LOAN", "DEPOSIT", "KYC", "TECHNICAL"]
    statuses = ["OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"]
    for i in range(1, 41):
        uid = 1 if i == 1 else (4 if i == 2 else (4 + i))
        cat = cats[i % len(cats)]
        st = statuses[i % len(statuses)]
        subj = f"Demo inquiry regarding {cat.lower()} service (#{i})"
        desc = "Synthetic customer grievance ticket created for Unity Bank support workflow demonstration."
        resp = "'Reviewed by Unity Bank demo support team. No real financial impact.'" if st in ("RESOLVED", "CLOSED") else "NULL"
        comp_vals.append(f"('UBT-{202600 + i}', {uid}, '{cat}', '{subj}', '{desc}', '{st}', {resp})")
    lines.append(
        "INSERT IGNORE INTO complaints (ticket_no, user_id, category, subject, description, status, admin_response) VALUES\n"
        + ",\n".join(comp_vals) + ";"
    )

    # 12. Ensure Rahul #1 and Demo #4 have each other as beneficiaries for instant transfers!
    lines.append("INSERT IGNORE INTO beneficiaries (user_id, beneficiary_name, beneficiary_account_number, nickname) VALUES (1, 'Aarav Deshmukh', 'UBDEMO100004', 'Aarav Demo'), (4, 'Rahul Sharma', '100000000001', 'Rahul'), (4, 'Priya Patel', '100000000002', 'Priya');")

    # 13. Ensure existing admin log reflects Unity Bank upgrade
    lines.append("UPDATE users SET customer_code = CONCAT('CUS', 100000 + user_id) WHERE customer_code IS NULL;")

    out_path = "D:/BankManagementSystem/database_unity_seed_500.sql"
    with open(out_path, "w", encoding="utf-8") as fh:
        fh.write("\n".join(lines) + "\n")
    print(f"Wrote {out_path}: {len(user_vals)} new users, {len(acct_vals)} new accounts, {len(txn_vals)} new txns, {len(card_vals)} cards, {len(fd_vals)} deposits, {len(doc_vals)} docs, {len(comp_vals)} complaints.")


if __name__ == "__main__":
    main()
