package com.dao;

import com.models.IssueRecord;
import com.models.IssueRecords;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class IssueDAO {
    private static final String ISSUED_XML_PATH = "WEB-INF/data/issued.xml";
    private File issuedFile;
    private String realPath;

    public IssueDAO() {
        String path = getClass().getClassLoader().getResource("").getPath();
        if (path == null || path.isEmpty()) {
            path = System.getProperty("user.dir");
        }
        String basePath = path.replace("WEB-INF/classes", "");
        issuedFile = new File(basePath, ISSUED_XML_PATH);
        issuedFile.getParentFile().mkdirs();
    }

    public void setIssuedFilePath(String realPath) {
        this.realPath = realPath;
        if (realPath != null) {
            issuedFile = new File(realPath, ISSUED_XML_PATH);
            issuedFile.getParentFile().mkdirs();
        }
    }

    public void issueBook(IssueRecord record) {
        try {
            IssueRecords records = loadIssueRecords();
            if (records.getIssueRecords() == null) {
                records.setIssueRecords(new ArrayList<>());
            }
            records.getIssueRecords().add(record);
            saveIssueRecords(records);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void returnBook(String recordId) {
        try {
            IssueRecords records = loadIssueRecords();
            if (records.getIssueRecords() != null) {
                for (IssueRecord record : records.getIssueRecords()) {
                    if (record.getRecordId().equals(recordId) && record.getReturnDate() == null) {
                        // Set return date to current date
                        java.time.LocalDate today = java.time.LocalDate.now();
                        record.setReturnDate(today.toString());
                        break;
                    }
                }
                saveIssueRecords(records);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<IssueRecord> findBooksByStudent(String studentId) {
        List<IssueRecord> results = new ArrayList<>();
        try {
            IssueRecords records = loadIssueRecords();
            if (records.getIssueRecords() != null) {
                for (IssueRecord record : records.getIssueRecords()) {
                    if (record.getStudentId().equals(studentId)) {
                        results.add(record);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    public IssueRecord findActiveIssueByBookId(String bookId) {
        try {
            IssueRecords records = loadIssueRecords();
            if (records.getIssueRecords() != null) {
                for (IssueRecord record : records.getIssueRecords()) {
                    if (record.getBookId().equals(bookId) && record.getReturnDate() == null) {
                        return record;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public IssueRecord findIssueRecordByRecordId(String recordId) {
        try {
            IssueRecords records = loadIssueRecords();
            if (records.getIssueRecords() != null) {
                for (IssueRecord record : records.getIssueRecords()) {
                    if (record.getRecordId().equals(recordId)) {
                        return record;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<IssueRecord> getAllIssueRecords() {
        try {
            IssueRecords records = loadIssueRecords();
            return records.getIssueRecords() != null ? records.getIssueRecords() : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private IssueRecords loadIssueRecords() throws JAXBException {
        if (!issuedFile.exists()) {
            return new IssueRecords();
        }
        JAXBContext jaxbContext = JAXBContext.newInstance(IssueRecords.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        return (IssueRecords) unmarshaller.unmarshall(issuedFile);
    }

    private void saveIssueRecords(IssueRecords records) throws JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(IssueRecords.class);
        Marshaller marshaller = jaxbContext.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(records, issuedFile);
    }
}

