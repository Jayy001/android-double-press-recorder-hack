package dev.skii.powerrec;

import android.service.quickaccesswallet.*;
import java.util.List;

// Only exists so PowerRec qualifies as the wallet app; WalletWatcher does the work.
public class WalletTrigger extends QuickAccessWalletService {
    @Override public void onWalletCardsRequested(GetWalletCardsRequest req, GetWalletCardsCallback cb) {
        cb.onSuccess(new GetWalletCardsResponse(List.of(), 0));
    }

    @Override public void onWalletCardSelected(SelectWalletCardRequest r) {}
    @Override public void onWalletDismissed() {}
}
