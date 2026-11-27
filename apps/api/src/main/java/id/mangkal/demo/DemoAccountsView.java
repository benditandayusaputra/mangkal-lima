package id.mangkal.demo;

import java.util.List;

public record DemoAccountsView(List<DemoAccount> accounts) {

    public DemoAccountsView {
        accounts = List.copyOf(accounts);
    }
}
