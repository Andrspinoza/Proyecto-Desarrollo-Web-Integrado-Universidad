package com.utp.quesale.complaints.domain.services;

import com.utp.quesale.complaints.domain.aggregates.Complaint;

public interface ComplaintNotifier {
    void sendCopies(Complaint complaint);
}
