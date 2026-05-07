package com.trustpay.config;

import com.trustpay.enums.*;
import com.trustpay.model.*;
import com.trustpay.repository.*;
import com.trustpay.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository    customerRepository;
    private final AccountRepository     accountRepository;
    private final TransactionRepository transactionRepository;
    private final FraudDetectionService fraudDetectionService;

    @Override
    @Transactional
    public void run(String... args) {
        if (customerRepository.count() > 0) return;
        log.info("=== TrustPay AI: Seeding demo data ===");
        List<Account> accounts = seedAll();
        seedTransactions(accounts);
        log.info("=== Seeding complete ===");
    }

    @SuppressWarnings("null")
    private List<Account> seedAll() {
        // ── 25 Customers ──────────────────────────────────────────────────────
        // Format: id, name, email, phone, address, city, country, kyc, riskScore
        Object[][] custs = {
            {"CUS-001","Arjun Sharma","arjun.s@gmail.com","+91-80-5550101","12 MG Road","Bangalore","India","VERIFIED",8.5},
            {"CUS-002","Priya Patel","priya.p@infosys.com","+91-80-5550102","45 Koramangala 4th Block","Bangalore","India","VERIFIED",12.0},
            {"CUS-003","Rohit Mehta","rohit.m@tcs.com","+91-22-5550103","88 Bandra West","Mumbai","India","VERIFIED",5.0},
            {"CUS-004","Sneha Reddy","sneha.r@wipro.com","+91-22-5550104","21 Andheri East","Mumbai","India","VERIFIED",18.5},
            {"CUS-005","Vikram Singh","vikram.s@hdfc.com","+91-11-5550105","7 Connaught Place","Delhi","India","VERIFIED",22.0},
            {"CUS-006","Anjali Nair","anjali.n@techm.com","+91-44-5550106","34 Anna Salai","Chennai","India","VERIFIED",9.0},
            {"CUS-007","Karan Malhotra","karan.m@amazon.in","+91-40-5550107","55 Hitech City","Hyderabad","India","VERIFIED",35.0},
            {"CUS-008","Deepa Iyer","deepa.i@cognizant.com","+91-80-5550108","99 Whitefield","Bangalore","India","PENDING",67.0},
            {"CUS-009","Suresh Kumar","suresh.k@reliance.com","+91-22-5550109","14 Nariman Point","Mumbai","India","VERIFIED",14.0},
            {"CUS-010","Meena Joshi","meena.j@hcl.com","+91-80-5550110","3 HSR Layout","Bangalore","India","VERIFIED",6.0},
            {"CUS-011","Alexandra Mitchell","a.mitchell@goldman.com","+1-212-5550111","123 Wall Street","New York","USA","VERIFIED",10.0},
            {"CUS-012","James O'Connor","james.o@jpmorgan.com","+1-312-5550112","456 Michigan Ave","Chicago","USA","VERIFIED",8.0},
            {"CUS-013","Elena Volkov","e.volkov@mail.ru","+44-20-5550113","88 Canary Wharf","London","UK","VERIFIED",72.0},
            {"CUS-014","Carlos Mendez","c.mendez@bancomer.mx","+1-305-5550114","321 Brickell Ave","Miami","USA","VERIFIED",28.0},
            {"CUS-015","Sophie Dubois","s.dubois@bnp.fr","+33-1-5550115","15 Rue de la Paix","Paris","France","VERIFIED",15.0},
            {"CUS-016","Marcus Wellington","m.well@ms.com","+1-617-5550116","One Beacon St","Boston","USA","VERIFIED",7.0},
            {"CUS-017","Kwame Asante","k.asante@ecobankgh.com","+233-30-5550117","12 Liberation Rd","Accra","Ghana","PENDING",48.0},
            {"CUS-018","Aisha Rahman","aisha.r@hbl.pk","+92-21-5550118","34 Chundrigar Rd","Karachi","Pakistan","PENDING",82.0},
            {"CUS-019","Robert Kincaid","r.kincaid@bridgewater.com","+1-212-5550119","200 Park Ave","New York","USA","VERIFIED",31.0},
            {"CUS-020","Tanaka Hiroshi","t.hiroshi@softbank.jp","+81-3-5550120","1-1 Marunouchi","Tokyo","Japan","VERIFIED",11.0},
            {"CUS-021","Liu Wei","liu.w@alibaba.com","+86-21-5550121","88 Lujiazui","Shanghai","China","PENDING",55.0},
            {"CUS-022","Fatima Al-Rashid","f.rashid@qibank.qa","+974-4-5550122","Corniche St","Doha","Qatar","VERIFIED",19.0},
            {"CUS-023","Ivan Petrov","i.petrov@sber.ru","+7-495-5550123","9 Tverskaya St","Moscow","Russia","PENDING",88.0},
            {"CUS-024","Amara Diallo","a.diallo@ecobank.sn","+221-33-5550124","Ave Cheikh Anta Diop","Dakar","Senegal","PENDING",61.0},
            {"CUS-025","John Blackwood","j.black@citadel.com","+1-312-5550125","131 S Dearborn St","Chicago","USA","VERIFIED",24.0},
        };

        List<Customer> customers = new ArrayList<>();
        for (Object[] r : custs) {
            customers.add(customerRepository.save(Customer.builder()
                .customerId((String)r[0]).fullName((String)r[1]).email((String)r[2])
                .phone((String)r[3]).address((String)r[4]).city((String)r[5])
                .country((String)r[6]).registrationDate(LocalDateTime.now().minusMonths(12))
                .active(true).kycStatus((String)r[7])
                .riskScore(BigDecimal.valueOf((Double)r[8])).build()));
        }

        // ── 25 Accounts (one per customer) ────────────────────────────────────
        Object[][] accs = {
            {"ACC-1001","CHECKING",245000.0,240000.0,50000.0,500000.0},
            {"ACC-1002","SAVINGS",89500.0,89500.0,10000.0,100000.0},
            {"ACC-1003","CHECKING",67000.0,65000.0,25000.0,250000.0},
            {"ACC-1004","BUSINESS",340000.0,330000.0,100000.0,1000000.0},
            {"ACC-1005","PREMIUM",920000.0,900000.0,200000.0,2000000.0},
            {"ACC-1006","SAVINGS",32000.0,32000.0,5000.0,50000.0},
            {"ACC-1007","CHECKING",78500.0,76000.0,30000.0,300000.0},
            {"ACC-1008","CHECKING",14500.0,13000.0,10000.0,100000.0},
            {"ACC-1009","BUSINESS",550000.0,540000.0,150000.0,1500000.0},
            {"ACC-1010","SAVINGS",22000.0,22000.0,5000.0,50000.0},
            {"ACC-1011","PREMIUM",1250000.0,1200000.0,300000.0,3000000.0},
            {"ACC-1012","CHECKING",67500.0,65000.0,25000.0,250000.0},
            {"ACC-1013","CHECKING",15700.0,14000.0,20000.0,200000.0},
            {"ACC-1014","BUSINESS",480000.0,460000.0,120000.0,1200000.0},
            {"ACC-1015","SAVINGS",54000.0,54000.0,15000.0,150000.0},
            {"ACC-1016","PREMIUM",1800000.0,1750000.0,500000.0,5000000.0},
            {"ACC-1017","CHECKING",8900.0,8000.0,10000.0,100000.0},
            {"ACC-1018","CHECKING",3200.0,3000.0,5000.0,50000.0},
            {"ACC-1019","PREMIUM",4500000.0,4400000.0,1000000.0,10000000.0},
            {"ACC-1020","SAVINGS",95000.0,95000.0,20000.0,200000.0},
            {"ACC-1021","BUSINESS",225000.0,220000.0,80000.0,800000.0},
            {"ACC-1022","SAVINGS",110000.0,110000.0,30000.0,300000.0},
            {"ACC-1023","CHECKING",4100.0,4000.0,5000.0,50000.0},
            {"ACC-1024","CHECKING",7800.0,7500.0,10000.0,100000.0},
            {"ACC-1025","PREMIUM",2200000.0,2150000.0,500000.0,5000000.0},
        };

        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < accs.length; i++) {
            Object[] r = accs[i];
            accounts.add(accountRepository.save(Account.builder()
                .accountNumber((String)r[0])
                .accountType(AccountType.valueOf((String)r[1]))
                .balance(BigDecimal.valueOf((Double)r[2]))
                .availableBalance(BigDecimal.valueOf((Double)r[3]))
                .currency("USD")
                .openedDate(LocalDateTime.now().minusMonths(18))
                .active(true)
                .dailyTransactionLimit(BigDecimal.valueOf((Double)r[4]))
                .monthlyTransactionLimit(BigDecimal.valueOf((Double)r[5]))
                .customer(customers.get(i))
                .build()));
        }
        return accounts;
    }

    private void seedTransactions(List<Account> a) {
        LocalDateTime now = LocalDateTime.now();
        // short helper aliases
        Account blr1=a.get(0),blr2=a.get(1),mum1=a.get(2),mum2=a.get(3),
                del=a.get(4),chn=a.get(5),hyd=a.get(6),blr3=a.get(7),
                mum3=a.get(8),blr4=a.get(9),nyc1=a.get(10),chi1=a.get(11),
                lon=a.get(12),mia=a.get(13),par=a.get(14),bos=a.get(15),
                pak=a.get(17),nyc2=a.get(18),tok=a.get(19),
                sha=a.get(20),doh=a.get(21),mos=a.get(22);
        // Accounts used for reference data only (not directly in transactions)
        @SuppressWarnings("unused") Account gha=a.get(16),dak=a.get(23),chi2=a.get(24);

        List<Object[]> txns = new ArrayList<>(Arrays.asList(
            // ── Normal Indian transactions ─────────────────────────────────
            t("TXN-001",TransactionType.PURCHASE,      2499.0, now.minusDays(30).withHour(14),"Grocery - BigBasket","BigBasket","Grocery","Bangalore, India","103.26.1.1","DEV-BLR1-01",blr1,"ACC-9001","ICICI Bank"),
            t("TXN-002",TransactionType.PAYMENT,       1200.0, now.minusDays(29).withHour(10),"Electricity bill","BESCOM","Utilities","Bangalore, India","103.26.1.1","DEV-BLR1-01",blr1,null,null),
            t("TXN-003",TransactionType.ONLINE_PAYMENT,599.0,  now.minusDays(28).withHour(20),"Netflix subscription","Netflix India","Entertainment","Bangalore, India","103.26.1.2","DEV-BLR2-01",blr2,null,null),
            t("TXN-004",TransactionType.TRANSFER,      15000.0,now.minusDays(27).withHour(11),"Rent payment","Family Transfer","Housing","Bangalore, India","103.26.1.2","DEV-BLR2-01",blr2,"ACC-9002","SBI"),
            t("TXN-005",TransactionType.ATM_WITHDRAWAL,5000.0, now.minusDays(26).withHour(12),"ATM cash","HDFC ATM","ATM","Mumbai, India","103.26.2.1","DEV-MUM1-01",mum1,null,null),
            t("TXN-006",TransactionType.PURCHASE,      3499.0, now.minusDays(25).withHour(16),"Flipkart shopping","Flipkart","E-Commerce","Mumbai, India","103.26.2.1","DEV-MUM1-01",mum1,null,null),
            t("TXN-007",TransactionType.PAYMENT,       8500.0, now.minusDays(24).withHour(9), "Insurance premium","LIC India","Insurance","Mumbai, India","103.26.2.2","DEV-MUM2-01",mum2,null,null),
            t("TXN-008",TransactionType.TRANSFER,      25000.0,now.minusDays(23).withHour(15),"Business payment","Trade Partner","Business","Mumbai, India","103.26.2.2","DEV-MUM2-01",mum2,"ACC-9003","Axis Bank"),
            t("TXN-009",TransactionType.PURCHASE,      4200.0, now.minusDays(22).withHour(13),"Amazon India","Amazon","E-Commerce","Delhi, India","103.26.3.1","DEV-DEL-01",del,null,null),
            t("TXN-010",TransactionType.ONLINE_PAYMENT,999.0,  now.minusDays(21).withHour(18),"Swiggy food order","Swiggy","Food Delivery","Chennai, India","103.26.4.1","DEV-CHN-01",chn,null,null),
            t("TXN-011",TransactionType.PURCHASE,      12500.0,now.minusDays(20).withHour(15),"Electronics","Croma","Electronics","Hyderabad, India","103.26.5.1","DEV-HYD-01",hyd,null,null),
            t("TXN-012",TransactionType.TRANSFER,      50000.0,now.minusDays(19).withHour(10),"Salary advance","Office Transfer","Payroll","Bangalore, India","103.26.1.1","DEV-BLR1-01",blr1,"ACC-9004","Kotak Bank"),
            t("TXN-013",TransactionType.PAYMENT,       3200.0, now.minusDays(18).withHour(11),"Mobile recharge","Airtel","Telecom","Bangalore, India","103.26.1.2","DEV-BLR2-01",blr2,null,null),
            t("TXN-014",TransactionType.PURCHASE,      7800.0, now.minusDays(17).withHour(14),"Restaurant","The Fatty Bao","Restaurant","Bangalore, India","103.26.1.4","DEV-BLR4-01",blr4,null,null),
            t("TXN-015",TransactionType.DEPOSIT,       100000.0,now.minusDays(16).withHour(9),"Salary credit","TCS Ltd","Payroll","Mumbai, India","103.26.2.3","DEV-MUM3-01",mum3,null,null),

            // ── International normal ───────────────────────────────────────
            t("TXN-016",TransactionType.PURCHASE,      245.99, now.minusDays(15).withHour(14),"Whole Foods","Whole Foods Market","Grocery","New York, USA","192.168.1.101","DEV-NYC1-01",nyc1,null,null),
            t("TXN-017",TransactionType.PAYMENT,       89.0,   now.minusDays(14).withHour(10),"Electric bill","ConEd","Utilities","New York, USA","192.168.1.101","DEV-NYC1-01",nyc1,null,null),
            t("TXN-018",TransactionType.ATM_WITHDRAWAL,500.0,  now.minusDays(13).withHour(12),"ATM cash","Chase ATM","ATM","Chicago, USA","10.0.0.15","DEV-CHI1-01",chi1,null,null),
            t("TXN-019",TransactionType.ONLINE_PAYMENT,199.99, now.minusDays(12).withHour(20),"Adobe CC","Adobe Inc","Software","Paris, France","82.64.12.200","DEV-PAR-01",par,null,null),
            t("TXN-020",TransactionType.PURCHASE,      450.0,  now.minusDays(11).withHour(16),"Electronics","Best Buy","Electronics","Miami, USA","172.16.0.55","DEV-MIA-01",mia,null,null),
            t("TXN-021",TransactionType.TRANSFER,      2500.0, now.minusDays(10).withHour(15),"Family support","Personal","Personal","Paris, France","82.64.12.200","DEV-PAR-01",par,"ACC-6661","BNP Paribas"),
            t("TXN-022",TransactionType.PURCHASE,      890.0,  now.minusDays(9).withHour(14),"Rolex boutique","Rolex","Luxury","New York, USA","10.20.30.40","DEV-NYC2-01",nyc2,null,null),
            t("TXN-023",TransactionType.PAYMENT,       320.0,  now.minusDays(8).withHour(11),"Insurance","MetLife","Insurance","Boston, USA","192.168.2.88","DEV-BOS-01",bos,null,null),
            t("TXN-024",TransactionType.ONLINE_PAYMENT,1200.0, now.minusDays(7).withHour(14),"Domain & hosting","AWS","Cloud Services","Tokyo, Japan","202.72.10.1","DEV-TOK-01",tok,null,null),
            t("TXN-025",TransactionType.TRANSFER,      5000.0, now.minusDays(6).withHour(10),"Business payment","Partner Co","Business","Doha, Qatar","185.50.10.1","DEV-DOH-01",doh,"ACC-9900","QNB"),

            // ── HIGH-RISK: Nigerian wire cluster (Elena Volkov) ────────────
            t("TXN-026",TransactionType.WIRE_TRANSFER, 25000.0,now.minusDays(5).withHour(2), "Urgent transfer","Anonymous","Wire Transfer","Lagos, Nigeria","185.220.101.5","UNKNOWN-001",lon,"ACC-8881","First Bank Nigeria"),
            t("TXN-027",TransactionType.WIRE_TRANSFER, 18500.0,now.minusDays(5).withHour(2).plusMinutes(8),"Business pay","Trade Co","Wire Transfer","Lagos, Nigeria","185.220.101.5","UNKNOWN-001",lon,"ACC-8882","First Bank Nigeria"),
            t("TXN-028",TransactionType.WIRE_TRANSFER, 12000.0,now.minusDays(5).withHour(2).plusMinutes(15),"Final payment","Trade Co","Wire Transfer","Lagos, Nigeria","185.220.101.5","UNKNOWN-001",lon,"ACC-8883","First Bank Nigeria"),

            // ── HIGH-RISK: Crypto + midnight (Aisha Rahman) ───────────────
            t("TXN-029",TransactionType.PURCHASE,      15000.0,now.minusDays(4).withHour(3), "Crypto exchange","Binance","Crypto","Karachi, Pakistan","103.200.25.10","UNKNOWN-002",pak,null,null),
            t("TXN-030",TransactionType.WITHDRAWAL,    10000.0,now.minusDays(4).withHour(3).plusMinutes(20),"ATM withdrawal","ATM Network","ATM","Phnom Penh, Cambodia","103.200.25.10","UNKNOWN-003",pak,null,null),
            t("TXN-031",TransactionType.ONLINE_PAYMENT,8500.0, now.minusDays(4).withHour(3).plusMinutes(40),"Online casino","BetOnline","Gambling","Curaçao","103.200.25.10","UNKNOWN-004",pak,null,null),

            // ── HIGH-RISK: Moscow suspicious (Ivan Petrov) ────────────────
            t("TXN-032",TransactionType.WIRE_TRANSFER, 45000.0,now.minusDays(3).withHour(1), "Investment","Shell Corp","Wire Transfer","Moscow, Russia","195.82.20.10","UNKNOWN-005",mos,"ACC-7771","VTB Bank"),
            t("TXN-033",TransactionType.WITHDRAWAL,    9000.0, now.minusDays(3).withHour(1).plusMinutes(10),"Cash out","ATM","ATM","Moscow, Russia","195.82.20.10","UNKNOWN-005",mos,null,null),

            // ── Structuring patterns (round number) ───────────────────────
            t("TXN-034",TransactionType.WITHDRAWAL,    9000.0, now.minusDays(2).withHour(11),"Cash withdrawal","ATM","ATM","Miami, USA","172.16.0.55","DEV-MIA-01",mia,null,null),
            t("TXN-035",TransactionType.WITHDRAWAL,    9000.0, now.minusDays(2).withHour(11).plusMinutes(25),"Cash withdrawal","ATM","ATM","Miami, USA","172.16.0.55","DEV-MIA-01",mia,null,null),
            t("TXN-036",TransactionType.WITHDRAWAL,    9000.0, now.minusDays(2).withHour(11).plusMinutes(50),"Cash withdrawal","ATM","ATM","Miami, USA","172.16.0.55","DEV-MIA-01",mia,null,null),

            // ── Large legitimate (Robert Kincaid) ─────────────────────────
            t("TXN-037",TransactionType.WIRE_TRANSFER,150000.0,now.minusDays(1).withHour(10),"Investment","Goldman Sachs","Investment","New York, USA","10.20.30.40","DEV-NYC2-01",nyc2,"ACC-7771","Goldman Sachs"),
            t("TXN-038",TransactionType.WIRE_TRANSFER,250000.0,now.minusDays(1).withHour(11),"Portfolio rebalance","Morgan Stanley","Investment","New York, USA","10.20.30.40","DEV-NYC2-01",nyc2,"ACC-7772","Morgan Stanley"),

            // ── India behavioral spike ─────────────────────────────────────
            t("TXN-039",TransactionType.TRANSFER,      85000.0,now.minusDays(1).withHour(14),"Unusual large txn","Unknown Merchant","Wire Transfer","Dubai, UAE","185.100.20.5","UNKNOWN-006",blr3,"ACC-5551","Emirates NBD"),
            t("TXN-040",TransactionType.PURCHASE,      45000.0,now.minusDays(1).withHour(3), "Midnight purchase","Unknown Store","Luxury","Singapore","103.10.5.22","UNKNOWN-007",hyd,null,null),

            // ── Recent normal Indian (last 24 hrs) ────────────────────────
            t("TXN-041",TransactionType.PURCHASE,      1299.0, now.minusHours(10),"Zomato food","Zomato","Food Delivery","Bangalore, India","103.26.1.1","DEV-BLR1-01",blr1,null,null),
            t("TXN-042",TransactionType.PAYMENT,       2500.0, now.minusHours(9), "Ola cab","Ola Cabs","Transport","Mumbai, India","103.26.2.1","DEV-MUM1-01",mum1,null,null),
            t("TXN-043",TransactionType.ONLINE_PAYMENT,4999.0, now.minusHours(8), "Myntra shopping","Myntra","E-Commerce","Hyderabad, India","103.26.5.1","DEV-HYD-01",hyd,null,null),
            t("TXN-044",TransactionType.ATM_WITHDRAWAL,3000.0, now.minusHours(7), "ATM cash","SBI ATM","ATM","Delhi, India","103.26.3.1","DEV-DEL-01",del,null,null),
            t("TXN-045",TransactionType.PURCHASE,      799.0,  now.minusHours(6), "Book purchase","Flipkart","Books","Chennai, India","103.26.4.1","DEV-CHN-01",chn,null,null),
            t("TXN-046",TransactionType.TRANSFER,      20000.0,now.minusHours(5), "Rent","Landlord","Housing","Bangalore, India","103.26.1.2","DEV-BLR2-01",blr2,"ACC-9010","HDFC Bank"),
            t("TXN-047",TransactionType.PAYMENT,       5500.0, now.minusHours(4), "Credit card bill","ICICI Bank","Finance","Mumbai, India","103.26.2.3","DEV-MUM3-01",mum3,null,null),
            t("TXN-048",TransactionType.ONLINE_PAYMENT,12000.0,now.minusHours(3), "Travel booking","MakeMyTrip","Travel","Mumbai, India","103.26.2.2","DEV-MUM2-01",mum2,null,null),
            t("TXN-049",TransactionType.PURCHASE,      650.0,  now.minusHours(2), "Pharmacy","Apollo Pharmacy","Healthcare","Chennai, India","103.26.4.1","DEV-CHN-01",chn,null,null),
            t("TXN-050",TransactionType.WIRE_TRANSFER, 30000.0,now.minusHours(1), "Suspicious late wire","Unknown","Wire Transfer","Bucharest, Romania","45.142.212.100","UNKNOWN-008",sha,"ACC-3331","Romanian Bank")
        ));

        for (Object[] row : txns) {
            Transaction txn = buildTxn(row);
            try {
                fraudDetectionService.analyzeTransaction(txn);
            } catch (Exception e) {
                txn.setStatus(TransactionStatus.COMPLETED);
                transactionRepository.save(txn);
            }
        }
        log.info("Seeded {} transactions", txns.size());
    }

    /** Helper to build a transaction data row */
    private Object[] t(String id, TransactionType type, double amount,
                        LocalDateTime ts, String desc, String merchant,
                        String category, String location, String ip,
                        String device, Account src, String destAcc, String destBank) {
        return new Object[]{id,type,amount,ts,desc,merchant,category,location,ip,device,src,destAcc,destBank};
    }

    private Transaction buildTxn(Object[] r) {
        return Transaction.builder()
            .transactionId((String)r[0])
            .type((TransactionType)r[1])
            .status(TransactionStatus.PENDING)
            .amount(BigDecimal.valueOf((Double)r[2]))
            .currency("USD")
            .timestamp((LocalDateTime)r[3])
            .description((String)r[4])
            .merchantName((String)r[5])
            .merchantCategory((String)r[6])
            .location((String)r[7])
            .ipAddress((String)r[8])
            .deviceId((String)r[9])
            .sourceAccount((Account)r[10])
            .destinationAccountNumber((String)r[11])
            .destinationBank((String)r[12])
            .build();
    }
}
