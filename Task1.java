import java.util.ArrayList;
import java.util.Date;
import java.util.List;

class LoanAccountService {

    public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {
        // FIX: Initialize the result list so result.add() does not throw NPE and no-match cases return an empty list, not null.
        List<LoanAccount> result = new ArrayList<>();

        // FIX: Treat a null input list as no accounts to process instead of throwing a NullPointerException.
        if (accounts == null) {
            return result;
        }

        // FIX: Use one consistent comparison time for the whole method execution.
        Date now = new Date();

        for (LoanAccount account : accounts) {
            Date dueDate = account.getDueDate();

            // FIX: dueDate can be null for restructured accounts, so skip those records before calling before().
            if (dueDate != null
                    && dueDate.before(now)
                    && account.getOutstandingBalance() > 0) {
                result.add(account);
            }
        }
        return result;
    }
}
