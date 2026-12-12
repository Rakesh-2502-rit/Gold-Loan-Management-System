(function (window) {
    "use strict";

    const STORAGE_KEY = "aurumvault_gold_loan_v1";
    const SESSION_KEY = "aurumvault_admin_session";
    const LTV_PERCENTAGE = 75.00;

    const PURITY_MAP = {
        24: 100.00,
        22: 91.67,
        20: 83.33,
        18: 75.00,
        16: 66.67,
        14: 58.33
    };

    const ADMINS = [
        { adminId: 1, username: "admin", password: "Admin@123", fullName: "Rakesh M.", role: "CHIEF_MANAGER" },
        { adminId: 2, username: "manager", password: "Manager@123", fullName: "Ananya Deshmukh", role: "LOAN_OFFICER" }
    ];

    function initialSeed() {
        return {
            customers: [
                { customerId: 1, customerCode: "CUST-1001", fullName: "Pandiarajan", dateOfBirth: "1988-05-14", gender: "MALE", phone: "9876543210", email: "pandiarajan@example.com", address: "42 MG Road, Indiranagar, Bengaluru, Karnataka 560038", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-4821", registrationDate: "2026-08-12" },
                { customerId: 2, customerCode: "CUST-1002", fullName: "Iyyapan", dateOfBirth: "1991-11-23", gender: "MALE", phone: "9845012345", email: "iyyapan@example.com", address: "18 Panampilly Nagar, Kochi, Kerala 682036", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7193", registrationDate: "2026-09-03" },
                { customerId: 3, customerCode: "CUST-1003", fullName: "Vadakku Praveen", dateOfBirth: "1982-02-09", gender: "MALE", phone: "9765432109", email: "vadakku.praveen@example.com", address: "74 Law College Road, Pune, Maharashtra 411004", idProofType: "PAN", idProofRef: "PAN-XXXX-892K", registrationDate: "2026-09-19" },
                { customerId: 4, customerCode: "CUST-1004", fullName: "Anbu", dateOfBirth: "1994-07-30", gender: "MALE", phone: "9900112233", email: "anbu@example.com", address: "112 Besant Nagar, Chennai, Tamil Nadu 600090", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-3350", registrationDate: "2026-10-08" },
                { customerId: 5, customerCode: "CUST-1005", fullName: "Rakesh", dateOfBirth: "1979-12-17", gender: "MALE", phone: "9811223344", email: "rakesh@example.com", address: "205 Jubilee Hills, Hyderabad, Telangana 500033", idProofType: "PASSPORT", idProofRef: "PASS-XXXX-6641", registrationDate: "2026-11-15" },
                { customerId: 6, customerCode: "CUST-1006", fullName: "Pacha Girish", dateOfBirth: "1992-04-18", gender: "MALE", phone: "9898765432", email: "pacha.girish@example.com", address: "88 MG Road, Kochi, Kerala 682016", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-9911", registrationDate: "2026-11-22" },
                { customerId: 7, customerCode: "CUST-1007", fullName: "Palani", dateOfBirth: "1990-03-11", gender: "MALE", phone: "9840112207", email: "palani@example.com", address: "14 Anna Salai, Teynampet, Chennai, Tamil Nadu 600018", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7007", registrationDate: "2026-12-01" },
                { customerId: 8, customerCode: "CUST-1008", fullName: "Rafie", dateOfBirth: "1991-06-22", gender: "MALE", phone: "9840112208", email: "rafie@example.com", address: "29 West Masi Street, Madurai, Tamil Nadu 625001", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7008", registrationDate: "2026-12-02" },
                { customerId: 9, customerCode: "CUST-1009", fullName: "Sheru Bhai", dateOfBirth: "1987-09-05", gender: "MALE", phone: "9840112209", email: "sheru.bhai@example.com", address: "51 Gandhipuram Cross Cut Rd, Coimbatore, Tamil Nadu 641012", idProofType: "PAN", idProofRef: "PAN-XXXX-7009B", registrationDate: "2026-12-04" },
                { customerId: 10, customerCode: "CUST-1010", fullName: "Vetrivel", dateOfBirth: "1993-01-19", gender: "MALE", phone: "9840112210", email: "vetrivel@example.com", address: "88 Thillai Nagar Main Rd, Tiruchirappalli, Tamil Nadu 620018", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7010", registrationDate: "2026-12-05" },
                { customerId: 11, customerCode: "CUST-1011", fullName: "Topper Praveen", dateOfBirth: "1995-08-14", gender: "MALE", phone: "9840112211", email: "topper.praveen@example.com", address: "12 Fairlands Main Rd, Salem, Tamil Nadu 636016", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7011", registrationDate: "2026-12-06" },
                { customerId: 12, customerCode: "CUST-1012", fullName: "REC Raja", dateOfBirth: "1989-11-27", gender: "MALE", phone: "9840112212", email: "rec.raja@example.com", address: "73 Palayamkottai High Rd, Tirunelveli, Tamil Nadu 627002", idProofType: "PAN", idProofRef: "PAN-XXXX-7012R", registrationDate: "2026-12-07" },
                { customerId: 13, customerCode: "CUST-1013", fullName: "Bullet Pandi", dateOfBirth: "1986-04-03", gender: "MALE", phone: "9840112213", email: "bullet.pandi@example.com", address: "36 OMR Navalur, Chengalpattu, Tamil Nadu 600130", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7013", registrationDate: "2026-12-08" },
                { customerId: 14, customerCode: "CUST-1014", fullName: "Poona Mani", dateOfBirth: "1992-10-30", gender: "MALE", phone: "9840112214", email: "poona.mani@example.com", address: "104 Avinashi Road, Peelamedu, Coimbatore, Tamil Nadu 641004", idProofType: "AADHAAR", idProofRef: "AADHAAR-XXXX-7014", registrationDate: "2026-12-09" }
            ],
            goldItems: [
                { goldId: 1, goldCode: "GLD-2001", customerId: 1, itemType: "Necklace", description: "22K Traditional Temple Gold Haram", grossWeight: 42.500, netWeight: 40.000, purityCarats: 22, purityPercentage: 91.67, marketPricePerGram: 7600.00, estimatedValue: 278676.80, pledgeDate: "2026-08-15", status: "PLEDGED" },
                { goldId: 2, goldCode: "GLD-2002", customerId: 1, itemType: "Bangles", description: "Pair of 22K Gold Carved Bangles", grossWeight: 24.000, netWeight: 23.500, purityCarats: 22, purityPercentage: 91.67, marketPricePerGram: 7600.00, estimatedValue: 163722.62, pledgeDate: "2026-08-15", status: "PLEDGED" },
                { goldId: 3, goldCode: "GLD-2003", customerId: 2, itemType: "Chain", description: "22K Rope Gold Chain with Hallmark", grossWeight: 30.200, netWeight: 30.000, purityCarats: 22, purityPercentage: 91.67, marketPricePerGram: 7600.00, estimatedValue: 209007.60, pledgeDate: "2026-09-05", status: "PLEDGED" },
                { goldId: 4, goldCode: "GLD-2004", customerId: 3, itemType: "Gold Coin", description: "24K 50g Sovereign Mint Gold Bar", grossWeight: 50.000, netWeight: 50.000, purityCarats: 24, purityPercentage: 100.00, marketPricePerGram: 7700.00, estimatedValue: 385000.00, pledgeDate: "2026-09-20", status: "RELEASED" },
                { goldId: 5, goldCode: "GLD-2005", customerId: 4, itemType: "Bridal Set", description: "22K Kemp Choker and Jhumka Set", grossWeight: 36.800, netWeight: 34.000, purityCarats: 22, purityPercentage: 91.67, marketPricePerGram: 7800.00, estimatedValue: 243108.84, pledgeDate: "2026-11-28", status: "PLEDGED" },
                { goldId: 6, goldCode: "GLD-2006", customerId: 5, itemType: "Ring", description: "18K Solitaire Band (Gold Weight Only)", grossWeight: 14.500, netWeight: 12.000, purityCarats: 18, purityPercentage: 75.00, marketPricePerGram: 7800.00, estimatedValue: 70200.00, pledgeDate: "2026-12-01", status: "AVAILABLE" },
                { goldId: 7, goldCode: "GLD-2007", customerId: 5, itemType: "Bracelet", description: "22K Heavy Men Kada Bracelet", grossWeight: 28.500, netWeight: 28.000, purityCarats: 22, purityPercentage: 91.67, marketPricePerGram: 7800.00, estimatedValue: 200207.28, pledgeDate: "2026-12-02", status: "AVAILABLE" },
                { goldId: 8, goldCode: "GLD-2008", customerId: 6, itemType: "Necklace", description: "22K Kasumala Necklace", grossWeight: 21.000, netWeight: 20.000, purityCarats: 22, purityPercentage: 91.67, marketPricePerGram: 7800.00, estimatedValue: 143005.20, pledgeDate: "2026-12-09", status: "RELEASED" },
                { goldId: 9, goldCode: "GLD-2009", customerId: 6, itemType: "Gold Coin", description: "24K 10g Sovereign Coin", grossWeight: 10.000, netWeight: 10.000, purityCarats: 24, purityPercentage: 100.00, marketPricePerGram: 7800.00, estimatedValue: 78000.00, pledgeDate: "2026-12-09", status: "RELEASED" }
            ],
            loans: [
                { loanId: 1, loanNumber: "GL-2026-0001", customerId: 1, approvedByName: "Rakesh M.", goldIds: [1, 2], totalGoldValue: 442399.42, ltvPercentage: 75.00, eligibleAmount: 331799.57, principalAmount: 300000.00, interestRate: 10.50, durationMonths: 12, interestAmount: 31500.00, totalPayable: 331500.00, amountPaid: 110000.00, outstandingBalance: 221500.00, status: "ACTIVE", applicationDate: "2026-08-15", approvalDate: "2026-08-15", disbursementDate: "2026-08-15", dueDate: "2027-08-15", closedDate: null, remarks: "Approved against 22K necklace and bangles" },
                { loanId: 2, loanNumber: "GL-2026-0002", customerId: 2, approvedByName: "Rakesh M.", goldIds: [3], totalGoldValue: 209007.60, ltvPercentage: 75.00, eligibleAmount: 156755.70, principalAmount: 140000.00, interestRate: 11.00, durationMonths: 6, interestAmount: 7700.00, totalPayable: 147700.00, amountPaid: 47700.00, outstandingBalance: 100000.00, status: "ACTIVE", applicationDate: "2026-09-05", approvalDate: "2026-09-06", disbursementDate: "2026-09-06", dueDate: "2027-03-06", closedDate: null, remarks: "Short-term working capital gold loan" },
                { loanId: 3, loanNumber: "GL-2026-0003", customerId: 3, approvedByName: "Rakesh M.", goldIds: [4], totalGoldValue: 385000.00, ltvPercentage: 75.00, eligibleAmount: 288750.00, principalAmount: 250000.00, interestRate: 9.60, durationMonths: 12, interestAmount: 24000.00, totalPayable: 274000.00, amountPaid: 274000.00, outstandingBalance: 0.00, status: "CLOSED", applicationDate: "2026-09-20", approvalDate: "2026-09-20", disbursementDate: "2026-09-20", dueDate: "2027-09-20", closedDate: "2026-11-25", remarks: "Closed early with full repayment" },
                { loanId: 4, loanNumber: "GL-2026-0004", customerId: 4, approvedByName: null, goldIds: [5], totalGoldValue: 243108.84, ltvPercentage: 75.00, eligibleAmount: 182331.63, principalAmount: 160000.00, interestRate: 10.00, durationMonths: 12, interestAmount: 16000.00, totalPayable: 176000.00, amountPaid: 0.00, outstandingBalance: 176000.00, status: "PENDING", applicationDate: "2026-11-28", approvalDate: null, disbursementDate: null, dueDate: null, closedDate: null, remarks: "Awaiting branch manager sanction" },
                { loanId: 5, loanNumber: "GL-2026-0005", customerId: 6, approvedByName: "Rakesh M.", goldIds: [8, 9], totalGoldValue: 221005.20, ltvPercentage: 75.00, eligibleAmount: 165753.90, principalAmount: 150000.00, interestRate: 10.00, durationMonths: 12, interestAmount: 15000.00, totalPayable: 165000.00, amountPaid: 165000.00, outstandingBalance: 0.00, status: "CLOSED", applicationDate: "2026-12-09", approvalDate: "2026-12-09", disbursementDate: "2026-12-09", dueDate: "2027-12-09", closedDate: "2026-12-09", remarks: "Closed upon full settlement" },
                { loanId: 6, loanNumber: "GL-2026-0006", customerId: 5, approvedByName: "Rakesh M.", goldIds: [6], totalGoldValue: 70200.00, ltvPercentage: 75.00, eligibleAmount: 52650.00, principalAmount: 40000.00, interestRate: 10.50, durationMonths: 6, interestAmount: 2100.00, totalPayable: 42100.00, amountPaid: 0.00, outstandingBalance: 42100.00, status: "REJECTED", applicationDate: "2026-12-09", approvalDate: "2026-12-09", disbursementDate: null, dueDate: null, closedDate: null, remarks: "Incomplete income verification" }
            ],
            repayments: [
                { repaymentId: 1, transactionId: "TXN-20260915-0001", loanId: 1, customerId: 1, recordedByName: "Rakesh M.", amountPaid: 60000.00, balanceBefore: 331500.00, balanceAfter: 271500.00, paymentMode: "UPI", referenceNote: "First monthly installment via NEFT/UPI", paymentDate: "2026-09-15 11:20:00" },
                { repaymentId: 2, transactionId: "TXN-20261015-0002", loanId: 1, customerId: 1, recordedByName: "Rakesh M.", amountPaid: 50000.00, balanceBefore: 271500.00, balanceAfter: 221500.00, paymentMode: "BANK_TRANSFER", referenceNote: "Second installment cleared", paymentDate: "2026-10-15 15:45:00" },
                { repaymentId: 3, transactionId: "TXN-20261006-0003", loanId: 2, customerId: 2, recordedByName: "Rakesh M.", amountPaid: 27700.00, balanceBefore: 147700.00, balanceAfter: 120000.00, paymentMode: "CASH", referenceNote: "Counter cash deposit", paymentDate: "2026-10-06 10:15:00" },
                { repaymentId: 4, transactionId: "TXN-20261106-0004", loanId: 2, customerId: 2, recordedByName: "Rakesh M.", amountPaid: 20000.00, balanceBefore: 120000.00, balanceAfter: 100000.00, paymentMode: "UPI", referenceNote: "UPI transfer ref #88231", paymentDate: "2026-11-06 16:30:00" },
                { repaymentId: 5, transactionId: "TXN-20261020-0005", loanId: 3, customerId: 3, recordedByName: "Rakesh M.", amountPaid: 124000.00, balanceBefore: 274000.00, balanceAfter: 150000.00, paymentMode: "BANK_TRANSFER", referenceNote: "Part closure payment", paymentDate: "2026-10-20 12:05:00" },
                { repaymentId: 6, transactionId: "TXN-20261125-0006", loanId: 3, customerId: 3, recordedByName: "Rakesh M.", amountPaid: 150000.00, balanceBefore: 150000.00, balanceAfter: 0.00, paymentMode: "BANK_TRANSFER", referenceNote: "Final full settlement and gold release", paymentDate: "2026-11-25 14:10:00" },
                { repaymentId: 7, transactionId: "TXN-20261209-0007", loanId: 5, customerId: 6, recordedByName: "Rakesh M.", amountPaid: 65000.00, balanceBefore: 165000.00, balanceAfter: 100000.00, paymentMode: "UPI", referenceNote: "Partial payment 1", paymentDate: "2026-12-09 18:10:00" },
                { repaymentId: 8, transactionId: "TXN-20261209-0008", loanId: 5, customerId: 6, recordedByName: "Rakesh M.", amountPaid: 100000.00, balanceBefore: 100000.00, balanceAfter: 0.00, paymentMode: "BANK_TRANSFER", referenceNote: "Final settlement", paymentDate: "2026-12-09 18:15:00" }
            ]
        };
    }

    function loadState() {
        try {
            const raw = window.localStorage.getItem(STORAGE_KEY);
            if (raw) {
                return JSON.parse(raw);
            }
        } catch (ignored) {}
        const seed = initialSeed();
        saveState(seed);
        return seed;
    }

    function saveState(state) {
        try {
            window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
        } catch (ignored) {}
    }

    function round2(n) {
        return Math.round((Number(n) + Number.EPSILON) * 100) / 100;
    }

    function todayISO() {
        const d = new Date();
        return d.toISOString().slice(0, 10);
    }

    function nowDateTime() {
        const d = new Date();
        return d.toISOString().slice(0, 19).replace("T", " ");
    }

    window.GoldVaultStore = {
        LTV_PERCENTAGE: LTV_PERCENTAGE,
        PURITY_MAP: PURITY_MAP,

        getAdminSession() {
            try {
                const raw = window.sessionStorage.getItem(SESSION_KEY);
                return raw ? JSON.parse(raw) : null;
            } catch (e) {
                return null;
            }
        },

        login(username, password) {
            const u = (username || "").trim();
            const match = ADMINS.find(a => a.username === u && a.password === password);
            if (!match) return null;
            const sessionUser = { adminId: match.adminId, username: match.username, fullName: match.fullName, role: match.role };
            window.sessionStorage.setItem(SESSION_KEY, JSON.stringify(sessionUser));
            return sessionUser;
        },

        logout() {
            window.sessionStorage.removeItem(SESSION_KEY);
        },

        resetDemoData() {
            const seed = initialSeed();
            saveState(seed);
            return seed;
        },

        getPurityPercentage(carats) {
            const c = parseInt(carats, 10);
            if (PURITY_MAP[c] !== undefined) return PURITY_MAP[c];
            return round2((c / 24) * 100);
        },

        calculateGoldValue(netWeight, pricePerGram, carats) {
            const purity = this.getPurityPercentage(carats);
            return round2(Number(netWeight) * Number(pricePerGram) * (purity / 100));
        },

        calculateSimpleInterest(principal, annualRate, months) {
            return round2((Number(principal) * Number(annualRate) * (Number(months) / 12)) / 100);
        },

        getCustomers(search) {
            const state = loadState();
            const q = (search || "").trim().toLowerCase();
            return state.customers
                .map(c => ({
                    ...c,
                    activeLoanCount: state.loans.filter(l => l.customerId === c.customerId && ["PENDING", "APPROVED", "ACTIVE"].includes(l.status)).length
                }))
                .filter(c => !q || String(c.customerId) === q || c.customerCode.toLowerCase().includes(q) || c.fullName.toLowerCase().includes(q) || c.phone.includes(q))
                .sort((a, b) => b.customerId - a.customerId);
        },

        getCustomerById(id) {
            return this.getCustomers("").find(c => c.customerId === Number(id)) || null;
        },

        saveCustomer(payload) {
            const state = loadState();
            const phone = (payload.phone || "").trim();
            const email = (payload.email || "").trim() || null;
            const id = payload.customerId ? Number(payload.customerId) : null;

            if (!/^[6-9][0-9]{9}$/.test(phone)) {
                throw new Error("Please enter a valid 10-digit mobile number starting with 6-9.");
            }
            if (state.customers.some(c => c.phone === phone && c.customerId !== id)) {
                throw new Error("Another customer is already registered with phone number " + phone + ".");
            }
            if (email && state.customers.some(c => c.email && c.email.toLowerCase() === email.toLowerCase() && c.customerId !== id)) {
                throw new Error("Another customer is already registered with email " + email + ".");
            }

            if (id) {
                const idx = state.customers.findIndex(c => c.customerId === id);
                if (idx < 0) throw new Error("Customer not found.");
                state.customers[idx] = { ...state.customers[idx], ...payload, customerId: id, phone, email };
                saveState(state);
                return state.customers[idx];
            } else {
                const nextId = state.customers.reduce((m, c) => Math.max(m, c.customerId), 0) + 1;
                const newCust = {
                    customerId: nextId,
                    customerCode: "CUST-" + (1000 + nextId),
                    fullName: payload.fullName.trim(),
                    dateOfBirth: payload.dateOfBirth,
                    gender: payload.gender,
                    phone,
                    email,
                    address: payload.address.trim(),
                    idProofType: payload.idProofType || "AADHAAR",
                    idProofRef: payload.idProofRef.trim(),
                    registrationDate: todayISO()
                };
                state.customers.push(newCust);
                saveState(state);
                return newCust;
            }
        },

        deleteCustomer(customerId) {
            const state = loadState();
            const id = Number(customerId);
            const hasLinks = state.goldItems.some(g => g.customerId === id) ||
                             state.loans.some(l => l.customerId === id) ||
                             state.repayments.some(r => r.customerId === id);
            if (hasLinks) {
                throw new Error("Cannot delete customer because linked gold pledges, loans, or repayment history exist.");
            }
            state.customers = state.customers.filter(c => c.customerId !== id);
            saveState(state);
        },

        getGoldItems(search, status, customerId) {
            const state = loadState();
            const q = (search || "").trim().toLowerCase();
            const st = (status || "ALL").toUpperCase();
            return state.goldItems
                .map(g => {
                    const cust = state.customers.find(c => c.customerId === g.customerId) || {};
                    return { ...g, customerCode: cust.customerCode || "", customerName: cust.fullName || "" };
                })
                .filter(g => st === "ALL" || g.status === st)
                .filter(g => !customerId || g.customerId === Number(customerId))
                .filter(g => !q || g.goldCode.toLowerCase().includes(q) || g.itemType.toLowerCase().includes(q) || g.description.toLowerCase().includes(q) || g.customerName.toLowerCase().includes(q))
                .sort((a, b) => b.goldId - a.goldId);
        },

        saveGoldItem(payload) {
            const state = loadState();
            const gross = Number(payload.grossWeight);
            const net = Number(payload.netWeight);
            const carats = parseInt(payload.purityCarats, 10);
            const price = Number(payload.marketPricePerGram);
            if (net <= 0 || gross <= 0 || net > gross) {
                throw new Error("Net weight must be greater than 0 and cannot exceed gross weight.");
            }
            const purityPct = this.getPurityPercentage(carats);
            const estVal = this.calculateGoldValue(net, price, carats);

            if (payload.goldId) {
                const idx = state.goldItems.findIndex(g => g.goldId === Number(payload.goldId));
                if (idx < 0) throw new Error("Gold item not found.");
                if (state.goldItems[idx].status !== "AVAILABLE") {
                    throw new Error("Only AVAILABLE gold items can be edited.");
                }
                state.goldItems[idx] = {
                    ...state.goldItems[idx],
                    itemType: payload.itemType,
                    description: payload.description.trim(),
                    grossWeight: gross,
                    netWeight: net,
                    purityCarats: carats,
                    purityPercentage: purityPct,
                    marketPricePerGram: price,
                    estimatedValue: estVal,
                    pledgeDate: payload.pledgeDate
                };
                saveState(state);
                return state.goldItems[idx];
            } else {
                const nextId = state.goldItems.reduce((m, g) => Math.max(m, g.goldId), 0) + 1;
                const item = {
                    goldId: nextId,
                    goldCode: "GLD-" + (2000 + nextId),
                    customerId: Number(payload.customerId),
                    itemType: payload.itemType,
                    description: payload.description.trim(),
                    grossWeight: gross,
                    netWeight: net,
                    purityCarats: carats,
                    purityPercentage: purityPct,
                    marketPricePerGram: price,
                    estimatedValue: estVal,
                    pledgeDate: payload.pledgeDate || todayISO(),
                    status: "AVAILABLE"
                };
                state.goldItems.push(item);
                saveState(state);
                return item;
            }
        },

        deleteGoldItem(goldId) {
            const state = loadState();
            const id = Number(goldId);
            const item = state.goldItems.find(g => g.goldId === id);
            if (!item) throw new Error("Gold item not found.");
            if (item.status !== "AVAILABLE" || state.loans.some(l => (l.goldIds || []).includes(id))) {
                throw new Error("Cannot delete gold item linked to loan history or non-AVAILABLE status.");
            }
            state.goldItems = state.goldItems.filter(g => g.goldId !== id);
            saveState(state);
        },

        getLoans(search, status, fromDate, toDate) {
            const state = loadState();
            const q = (search || "").trim().toLowerCase();
            const st = (status || "ALL").toUpperCase();
            return state.loans
                .map(l => {
                    const cust = state.customers.find(c => c.customerId === l.customerId) || {};
                    const items = state.goldItems.filter(g => (l.goldIds || []).includes(g.goldId));
                    return {
                        ...l,
                        customerCode: cust.customerCode || "",
                        customerName: cust.fullName || "",
                        customerPhone: cust.phone || "",
                        customerAddress: cust.address || "",
                        goldItems: items
                    };
                })
                .filter(l => st === "ALL" || l.status === st)
                .filter(l => !fromDate || l.applicationDate >= fromDate)
                .filter(l => !toDate || l.applicationDate <= toDate)
                .filter(l => !q || l.loanNumber.toLowerCase().includes(q) || String(l.loanId) === q || l.customerName.toLowerCase().includes(q) || l.customerCode.toLowerCase().includes(q) || l.customerPhone.includes(q))
                .sort((a, b) => b.loanId - a.loanId);
        },

        getLoanByQuery(query) {
            const q = (query || "").trim().toLowerCase();
            if (!q) return null;
            return this.getLoans("", "ALL").find(l => l.loanNumber.toLowerCase() === q || String(l.loanId) === q) || null;
        },

        createLoan(payload) {
            const state = loadState();
            const customerId = Number(payload.customerId);
            const goldIds = (payload.goldIds || []).map(Number);
            if (goldIds.length === 0) throw new Error("Select at least one available gold item.");

            const selectedGold = state.goldItems.filter(g => goldIds.includes(g.goldId) && g.customerId === customerId && g.status === "AVAILABLE");
            if (selectedGold.length !== goldIds.length) {
                throw new Error("One or more selected gold items are no longer available.");
            }

            const totalGoldValue = round2(selectedGold.reduce((s, g) => s + g.estimatedValue, 0));
            const eligibleAmount = round2(totalGoldValue * (LTV_PERCENTAGE / 100));
            const principal = round2(Number(payload.principalAmount));
            const rate = round2(Number(payload.interestRate));
            const months = parseInt(payload.durationMonths, 10);

            if (principal <= 0) throw new Error("Principal amount must be greater than zero.");
            if (principal > eligibleAmount) {
                throw new Error("Requested amount (₹" + principal.toFixed(2) + ") exceeds eligible " + LTV_PERCENTAGE + "% LTV limit (₹" + eligibleAmount.toFixed(2) + ").");
            }
            const interestAmount = this.calculateSimpleInterest(principal, rate, months);
            const totalPayable = round2(principal + interestAmount);

            const nextId = state.loans.reduce((m, l) => Math.max(m, l.loanId), 0) + 1;
            const loan = {
                loanId: nextId,
                loanNumber: "GL-" + new Date().getFullYear() + "-" + String(nextId).padStart(4, "0"),
                customerId,
                approvedByName: null,
                goldIds,
                totalGoldValue,
                ltvPercentage: LTV_PERCENTAGE,
                eligibleAmount,
                principalAmount: principal,
                interestRate: rate,
                durationMonths: months,
                interestAmount,
                totalPayable,
                amountPaid: 0.00,
                outstandingBalance: totalPayable,
                status: "PENDING",
                applicationDate: todayISO(),
                approvalDate: null,
                disbursementDate: null,
                dueDate: null,
                closedDate: null,
                remarks: (payload.remarks || "").trim()
            };

            state.loans.push(loan);
            state.goldItems.forEach(g => {
                if (goldIds.includes(g.goldId)) g.status = "PLEDGED";
            });
            saveState(state);
            return loan;
        },

        updateLoanStatus(loanId, action, remarks) {
            const state = loadState();
            const admin = this.getAdminSession();
            const loan = state.loans.find(l => l.loanId === Number(loanId));
            if (!loan) throw new Error("Loan not found.");
            const today = todayISO();

            if (action === "approve") {
                if (loan.status !== "PENDING") throw new Error("Only PENDING loans can be approved.");
                if (loan.principalAmount > loan.eligibleAmount) throw new Error("Principal exceeds eligible LTV limit.");
                loan.status = "ACTIVE";
                loan.approvedByName = admin ? admin.fullName : "Rakesh M.";
                loan.approvalDate = today;
                loan.disbursementDate = today;
                const due = new Date();
                due.setMonth(due.getMonth() + loan.durationMonths);
                loan.dueDate = due.toISOString().slice(0, 10);
                if (remarks) loan.remarks = remarks;
            } else if (action === "sanction") {
                if (loan.status !== "PENDING") throw new Error("Only PENDING loans can be sanctioned.");
                loan.status = "APPROVED";
                loan.approvedByName = admin ? admin.fullName : "Rakesh M.";
                loan.approvalDate = today;
                if (remarks) loan.remarks = remarks;
            } else if (action === "disburse") {
                if (loan.status !== "APPROVED") throw new Error("Only APPROVED loans can be disbursed.");
                loan.status = "ACTIVE";
                loan.disbursementDate = today;
                const due = new Date();
                due.setMonth(due.getMonth() + loan.durationMonths);
                loan.dueDate = due.toISOString().slice(0, 10);
            } else if (action === "reject") {
                if (!["PENDING", "APPROVED"].includes(loan.status)) throw new Error("Only PENDING or APPROVED loans can be rejected.");
                loan.status = "REJECTED";
                loan.approvedByName = admin ? admin.fullName : "Rakesh M.";
                loan.approvalDate = today;
                if (remarks) loan.remarks = remarks;
                state.goldItems.forEach(g => {
                    if ((loan.goldIds || []).includes(g.goldId)) g.status = "AVAILABLE";
                });
            }
            saveState(state);
            return loan;
        },

        getRepayments(search, fromDate, toDate, loanId) {
            const state = loadState();
            const q = (search || "").trim().toLowerCase();
            return state.repayments
                .map(r => {
                    const loan = state.loans.find(l => l.loanId === r.loanId) || {};
                    const cust = state.customers.find(c => c.customerId === r.customerId) || {};
                    return {
                        ...r,
                        loanNumber: loan.loanNumber || "",
                        customerCode: cust.customerCode || "",
                        customerName: cust.fullName || "",
                        customerPhone: cust.phone || ""
                    };
                })
                .filter(r => !loanId || r.loanId === Number(loanId))
                .filter(r => !fromDate || r.paymentDate.slice(0, 10) >= fromDate)
                .filter(r => !toDate || r.paymentDate.slice(0, 10) <= toDate)
                .filter(r => !q || r.transactionId.toLowerCase().includes(q) || r.loanNumber.toLowerCase().includes(q) || r.customerName.toLowerCase().includes(q) || r.customerPhone.includes(q))
                .sort((a, b) => b.repaymentId - a.repaymentId);
        },

        recordRepayment(loanId, amountPaid, paymentMode, referenceNote) {
            const state = loadState();
            const admin = this.getAdminSession();
            const loan = state.loans.find(l => l.loanId === Number(loanId));
            if (!loan) throw new Error("Loan not found.");
            if (loan.status !== "ACTIVE") throw new Error("Repayments can only be recorded for ACTIVE loans.");

            const amt = round2(Number(amountPaid));
            if (amt <= 0) throw new Error("Repayment amount must be greater than zero.");
            if (amt > loan.outstandingBalance) {
                throw new Error("Repayment amount (₹" + amt.toFixed(2) + ") exceeds outstanding balance (₹" + loan.outstandingBalance.toFixed(2) + ").");
            }

            const balanceBefore = loan.outstandingBalance;
            const balanceAfter = round2(balanceBefore - amt);
            loan.amountPaid = round2(loan.amountPaid + amt);
            loan.outstandingBalance = balanceAfter;

            if (balanceAfter === 0) {
                loan.status = "CLOSED";
                loan.closedDate = todayISO();
                state.goldItems.forEach(g => {
                    if ((loan.goldIds || []).includes(g.goldId)) g.status = "RELEASED";
                });
            }

            const nextId = state.repayments.reduce((m, r) => Math.max(m, r.repaymentId), 0) + 1;
            const dStr = todayISO().replace(/-/g, "");
            const txn = {
                repaymentId: nextId,
                transactionId: "TXN-" + dStr + "-" + String(nextId).padStart(4, "0"),
                loanId: loan.loanId,
                customerId: loan.customerId,
                recordedByName: admin ? admin.fullName : "Rakesh M.",
                amountPaid: amt,
                balanceBefore,
                balanceAfter,
                paymentMode: paymentMode || "CASH",
                referenceNote: (referenceNote || "").trim(),
                paymentDate: nowDateTime()
            };
            state.repayments.push(txn);
            saveState(state);
            return txn;
        },

        getDashboardStats() {
            const state = loadState();
            const statusCounts = {
                ACTIVE: state.loans.filter(l => l.status === "ACTIVE").length,
                PENDING: state.loans.filter(l => l.status === "PENDING").length,
                APPROVED: state.loans.filter(l => l.status === "APPROVED").length,
                CLOSED: state.loans.filter(l => l.status === "CLOSED").length,
                REJECTED: state.loans.filter(l => l.status === "REJECTED").length
            };
            const totalLoanAmount = round2(state.loans.filter(l => ["APPROVED", "ACTIVE", "CLOSED"].includes(l.status)).reduce((s, l) => s + l.principalAmount, 0));
            const totalOutstandingBalance = round2(state.loans.filter(l => ["APPROVED", "ACTIVE"].includes(l.status)).reduce((s, l) => s + l.outstandingBalance, 0));
            const totalRepaymentsCollected = round2(state.repayments.reduce((s, r) => s + r.amountPaid, 0));
            const totalPledgedGoldValue = round2(state.goldItems.filter(g => g.status === "PLEDGED").reduce((s, g) => s + g.estimatedValue, 0));

            const monthlyMap = {};
            const monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
            state.repayments.forEach(r => {
                const ym = r.paymentDate.slice(0, 7);
                const [y, m] = ym.split("-");
                const label = monthNames[parseInt(m, 10) - 1] + " " + y;
                if (!monthlyMap[ym]) monthlyMap[ym] = { ym, label, amount: 0 };
                monthlyMap[ym].amount = round2(monthlyMap[ym].amount + r.amountPaid);
            });
            const monthlyCollections = Object.values(monthlyMap).sort((a, b) => a.ym.localeCompare(b.ym));

            return {
                totalCustomers: state.customers.length,
                totalLoans: state.loans.length,
                activeLoans: statusCounts.ACTIVE,
                pendingLoans: statusCounts.PENDING,
                totalLoanAmount,
                totalRepaymentsCollected,
                totalOutstandingBalance,
                totalPledgedGoldValue,
                statusCounts,
                monthlyCollections,
                recentCustomers: this.getCustomers("").slice(0, 5),
                recentTransactions: this.getRepayments("", "", "").slice(0, 6)
            };
        }
    };
})(window);
