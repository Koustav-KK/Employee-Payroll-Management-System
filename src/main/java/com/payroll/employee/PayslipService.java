package com.payroll.employee;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.payroll.employee.model.Developer;
import com.payroll.employee.model.Employee;
import com.payroll.employee.model.Manager;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

@Service
public class PayslipService
{
    private static final Color NAVY = new Color(0x0F1F3D);
    private static final Color SOFT = new Color(0xEFF4FF);
    private static final Color BORDER = new Color(0xE5E7EB);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color TEXT = new Color(0x111827);

    private static final String RUPEE = "\u20B9";
    private static final String DASH = "\u2014";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final PayrollRepository payrollRepository;
    private final BaseFont regular;
    private final BaseFont bold;

    public PayslipService(PayrollRepository payrollRepository)
    {
        this.payrollRepository = payrollRepository;
        this.regular = loadFont("fonts/DejaVuSans.ttf");
        this.bold = loadFont("fonts/DejaVuSans-Bold.ttf");
    }

    private static BaseFont loadFont(String path)
    {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            byte[] bytes = in.readAllBytes();
            return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, bytes, null);
        } catch (IOException | DocumentException e) {
            throw new IllegalStateException("Could not load font " + path, e);
        }
    }

    public byte[] generatePayslip(Long payrollId)
    {
        Payroll payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() -> new IllegalArgumentException("Payment record not found"));
        Employee employee = payroll.getEmployee();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            addHeader(document, payroll);
            addDetails(document, payroll, employee);
            addEarnings(document, payroll, employee);
            addNetPay(document, payroll);
            addFooter(document);

            document.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new RuntimeException("Failed to generate payslip PDF", e);
        }
    }
    private Font font(BaseFont base, float size, Color color)
    {
        return new Font(base, size, Font.NORMAL, color);
    }

    private PdfPCell cell(String text, Font font)
    {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(6);
        return cell;
    }

    private PdfPCell rightCell(String text, Font font)
    {
        PdfPCell cell = cell(text, font);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    private PdfPCell underline(PdfPCell cell)
    {
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(BORDER);
        cell.setBorderWidth(0.75f);
        return cell;
    }

    private String rupees(BigDecimal amount)
    {
        String plain = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        int dot = plain.indexOf('.');
        String whole = plain.substring(0, dot);
        String paise = plain.substring(dot);

        if (whole.length() > 3) {
            String lastThree = whole.substring(whole.length() - 3);
            String rest = whole.substring(0, whole.length() - 3)
                    .replaceAll("\\B(?=(\\d{2})+(?!\\d))", ",");
            whole = rest + "," + lastThree;
        }
        return RUPEE + whole + paise;
    }

    private String period(Payroll payroll)
    {
        return Month.of(payroll.getMonth()).getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + payroll.getYear();
    }

    private String orDash(String value)
    {
        return value == null || value.isBlank() ? DASH : value;
    }

    private String bonusLabel(Employee employee)
    {
        if (employee instanceof Manager) return "Team Bonus";
        if (employee instanceof Developer) return "Project Bonus";
        return "Bonus";
    }

    private void addHeader(Document document, Payroll payroll) throws DocumentException
    {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        PdfPCell left = new PdfPCell();
        left.addElement(new Paragraph("Paydesk", font(bold, 20, NAVY)));
        left.addElement(new Paragraph("Employee Payroll Management System", font(regular, 9, MUTED)));

        Paragraph title = new Paragraph("PAYSLIP", font(bold, 20, NAVY));
        title.setAlignment(Element.ALIGN_RIGHT);
        Paragraph month = new Paragraph(period(payroll), font(regular, 10, MUTED));
        month.setAlignment(Element.ALIGN_RIGHT);

        PdfPCell right = new PdfPCell();
        right.addElement(title);
        right.addElement(month);

        for (PdfPCell cell : new PdfPCell[] { left, right }) {
            cell.setBorder(Rectangle.BOTTOM);
            cell.setBorderColor(NAVY);
            cell.setBorderWidth(2);
            cell.setPaddingBottom(12);
        }

        table.addCell(left);
        table.addCell(right);
        document.add(table);
    }

    private void addDetails(Document document, Payroll payroll, Employee employee) throws DocumentException
    {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 1.2f, 2f, 1.1f, 1.5f });
        table.setSpacingBefore(16);

        addRow(table, "Employee Name", employee.getName());
        addRow(table, "Pay Period", period(payroll));
        addRow(table, "Employee ID", String.valueOf(employee.getId()));
        addRow(table, "Generated On", LocalDate.now().format(DATE));
        addRow(table, "Designation", orDash(employee.getDesignation()));
        addRow(table, "Joining Date",
                employee.getJoiningDate() == null ? DASH : employee.getJoiningDate().format(DATE));
        addRow(table, "Department", orDash(employee.getDepartment()));
        addRow(table, "Payslip No.", "#" + payroll.getId());

        document.add(table);
    }

    private void addRow(PdfPTable table, String label, String value)
    {
        table.addCell(cell(label, font(regular, 9, MUTED)));
        table.addCell(cell(value, font(bold, 10, TEXT)));
    }


    private void addEarnings(Document document, Payroll payroll, Employee employee) throws DocumentException
    {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 3f, 1f });
        table.setSpacingBefore(20);

        Font head = font(bold, 10, NAVY);
        PdfPCell headLabel = cell("Earnings", head);
        PdfPCell headAmount = rightCell("Amount", head);
        headLabel.setBackgroundColor(SOFT);
        headAmount.setBackgroundColor(SOFT);
        table.addCell(headLabel);
        table.addCell(headAmount);

        Font body = font(regular, 10, TEXT);
        table.addCell(underline(cell("Basic Salary", body)));
        table.addCell(underline(rightCell(rupees(payroll.getBaseSalary()), body)));

        BigDecimal bonus = payroll.getCalculatedSalary().subtract(payroll.getBaseSalary());
        if (bonus.signum() > 0) {
            table.addCell(underline(cell(bonusLabel(employee), body)));
            table.addCell(underline(rightCell(rupees(bonus), body)));
        }

        Font total = font(bold, 10, TEXT);
        table.addCell(cell("Total Earnings", total));
        table.addCell(rightCell(rupees(payroll.getCalculatedSalary()), total));

        document.add(table);
    }

    private void addNetPay(Document document, Payroll payroll) throws DocumentException
    {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(20);

        PdfPCell label = cell("NET PAY", font(bold, 12, Color.WHITE));
        PdfPCell amount = rightCell(rupees(payroll.getCalculatedSalary()), font(bold, 18, Color.WHITE));
        for (PdfPCell cell : new PdfPCell[] { label, amount }) {
            cell.setBackgroundColor(NAVY);
            cell.setPadding(14);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        }
        table.addCell(label);
        table.addCell(amount);
        document.add(table);

        Paragraph words = new Paragraph(
                "Amount in words: " + inWords(payroll.getCalculatedSalary()),
                font(regular, 9, MUTED));
        words.setSpacingBefore(6);
        document.add(words);
    }

    private void addFooter(Document document) throws DocumentException
    {
        Paragraph note = new Paragraph(
                "This is a computer-generated payslip and does not require a signature.",
                font(regular, 8, MUTED));
        note.setAlignment(Element.ALIGN_CENTER);
        note.setSpacingBefore(36);
        document.add(note);
    }

    private static final String[] ONES = {
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    };
    private static final String[] TENS = {
            "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };

    private String inWords(BigDecimal amount)
    {
        BigDecimal value = amount.setScale(2, RoundingMode.HALF_UP);
        long rupees = value.longValue();
        int paise = value.remainder(BigDecimal.ONE).movePointRight(2).intValue();

        String words = "Rupees " + indianWords(rupees);
        if (paise > 0) {
            words += " and " + belowHundred(paise) + " Paise";
        }
        return words + " Only";
    }

    private String indianWords(long n)
    {
        if (n == 0) return "Zero";

        long crore = n / 10_000_000;
        n %= 10_000_000;
        long lakh = n / 100_000;
        n %= 100_000;
        long thousand = n / 1_000;
        n %= 1_000;

        StringBuilder sb = new StringBuilder();
        if (crore > 0) sb.append(indianWords(crore)).append(" Crore ");
        if (lakh > 0) sb.append(belowHundred((int) lakh)).append(" Lakh ");
        if (thousand > 0) sb.append(belowHundred((int) thousand)).append(" Thousand ");
        if (n > 0) sb.append(belowThousand((int) n));
        return sb.toString().trim();
    }

    private String belowThousand(int n)
    {
        if (n < 100) return belowHundred(n);
        String rest = belowHundred(n % 100);
        return ONES[n / 100] + " Hundred" + (rest.isEmpty() ? "" : " " + rest);
    }

    private String belowHundred(int n)
    {
        if (n < 20) return ONES[n];
        return TENS[n / 10] + (n % 10 > 0 ? " " + ONES[n % 10] : "");
    }
}