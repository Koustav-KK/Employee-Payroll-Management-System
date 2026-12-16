package com.payroll.employee;

import java.io.IOException;
import java.io.InputStream;

public interface PhotoStorage {

    void save(String filename, InputStream data, long size, String contentType) throws IOException;

    byte[] load(String filename) throws IOException;

    void delete(String filename) throws IOException;
}