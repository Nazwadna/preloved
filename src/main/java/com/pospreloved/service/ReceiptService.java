package com.pospreloved.service;

import com.pospreloved.entity.TransactionHeader;

import java.io.File;
import java.io.IOException;

public interface ReceiptService {
    File generateReceipt(TransactionHeader transaction) throws IOException;
}
