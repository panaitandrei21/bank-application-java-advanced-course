package com.luxoft.bankapp.tests;

import com.luxoft.bankapp.domain.*;
import com.luxoft.bankapp.exceptions.ClientExistsException;
import com.luxoft.bankapp.service.BankReportStreams;
import com.luxoft.bankapp.service.BankService;
import org.junit.Before;
import org.junit.Test;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;

import static org.junit.Assert.assertEquals;

public class BankReportStreamsTest {

    private Bank bank;
    private BankReportStreams report;

    @Before
    public void setUp() throws ClientExistsException {
        bank = new Bank();
        report = new BankReportStreams();

        Client client1 = new Client("John Smith", Gender.MALE, "New York");
        client1.addAccount(new SavingAccount(1, 1000));
        client1.addAccount(new CheckingAccount(2, 2000, 500));
        BankService.addClient(bank, client1);

        Client client2 = new Client("Jane Smith", Gender.FEMALE, "London");
        client2.addAccount(new SavingAccount(3, 3000));
        client2.addAccount(new CheckingAccount(4, 4000, 1000));
        BankService.addClient(bank, client2);

        Client client3 = new Client("Peter Jones", Gender.MALE, "New York");
        client3.addAccount(new SavingAccount(5, 5000));
        BankService.addClient(bank, client3);
    }

    @Test
    public void testGetNumberOfClients() {
        assertEquals(3, report.getNumberOfClients(bank));
    }

    @Test
    public void testGetNumberOfAccounts() {
        assertEquals(5, report.getNumberOfAccounts(bank));
    }

    @Test
    public void testGetClientsSorted() {
        SortedSet<Client> clients = report.getClientsSorted(bank);
        assertEquals("Jane Smith", clients.first().getName());
        assertEquals("Peter Jones", clients.last().getName());
    }

    @Test
    public void testGetTotalSumInAccounts() {
        assertEquals(15000, report.getTotalSumInAccounts(bank), 0.0);
    }

    @Test
    public void testGetAccountsSortedBySum() {
        SortedSet<Account> accounts = report.getAccountsSortedBySum(bank);
        assertEquals(1000, accounts.first().getBalance(), 0.0);
        assertEquals(5000, accounts.last().getBalance(), 0.0);
    }

    @Test
    public void testGetBankCreditSum() {
        // No accounts with negative balance in the setup
        assertEquals(0, report.getBankCreditSum(bank), 0.0);
    }

    @Test
    public void testGetCustomerAccounts() {
        Map<Client, Collection<Account>> customerAccounts = report.getCustomerAccounts(bank);
        assertEquals(3, customerAccounts.size());
        assertEquals(2, customerAccounts.entrySet().stream()
                .filter(entry -> entry.getKey().getName().equals("John Smith"))
                .findFirst().get().getValue().size());
    }

    @Test
    public void testGetClientsByCity() {
        Map<String, List<Client>> clientsByCity = report.getClientsByCity(bank);
        assertEquals(2, clientsByCity.size());
        assertEquals(2, clientsByCity.get("New York").size());
        assertEquals(1, clientsByCity.get("London").size());
    }
}
