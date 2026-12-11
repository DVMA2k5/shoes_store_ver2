package services;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.List;

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.ImportRow;
import com.shoesstore.service.ReportService.LineRow;
import com.shoesstore.service.ReportService.OrderRow;
import com.shoesstore.service.SalesService;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

/**
 * Xuất hóa đơn bán hàng và phiếu nhập ra file PDF (hỗ trợ tiếng Việt).
 */
public final class PDFWriter {

  public static final String SHOP_NAME = "SHOES STORE";
  public static final String SHOP_ADDRESS = "273 An Dương Vương, Phường 3, Quận 5, TP.HCM";
  public static final String SHOP_PHONE = "0908 141 453";

  private static PDFWriter instance;

  private final Font fontTitle;
  private final Font fontBold;
  private final Font fontNormal;
  private final Font fontSmall;

  private PDFWriter() {
    try (InputStream in = PDFWriter.class.getResourceAsStream("/resources/fonts/Arial.ttf")) {
      if (in == null) {
        throw new IOException("Không tìm thấy font /resources/fonts/Arial.ttf");
      }
      byte[] bytes = in.readAllBytes();
      BaseFont bf = BaseFont.createFont("Arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, bytes, null);
      fontTitle = new Font(bf, 18, Font.BOLD);
      fontBold = new Font(bf, 11, Font.BOLD);
      fontNormal = new Font(bf, 11, Font.NORMAL);
      fontSmall = new Font(bf, 9, Font.ITALIC, BaseColor.DARK_GRAY);
    } catch (IOException | DocumentException e) {
      throw new IllegalStateException("Không khởi tạo được font PDF: " + e.getMessage(), e);
    }
  }

  public static synchronized PDFWriter getInstance() {
    if (instance == null) {
      instance = new PDFWriter();
    }
    return instance;
  }

  /** Xuất hóa đơn bán hàng. */
  public void exportOrder(int orderId, String filePath) {
    OrderRow order = ReportService.getOrder(orderId);
    if (order == null) {
      throw new IllegalArgumentException("Không tìm thấy hóa đơn #" + orderId);
    }
    List<LineRow> lines = ReportService.getOrderLines(orderId);
    Document doc = new Document(PageSize.A5, 28, 28, 28, 28);
    try (FileOutputStream out = new FileOutputStream(filePath)) {
      PdfWriter.getInstance(doc, out);
      doc.open();
      header(doc);
      Paragraph title = new Paragraph("HÓA ĐƠN BÁN HÀNG", fontTitle);
      title.setAlignment(Element.ALIGN_CENTER);
      title.setSpacingAfter(8);
      doc.add(title);
      if (order.status() != null && order.status().equalsIgnoreCase("cancelled")) {
        Paragraph c = new Paragraph("(ĐÃ HỦY)", fontBold);
        c.setAlignment(Element.ALIGN_CENTER);
        doc.add(c);
      }

      SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
      doc.add(new Paragraph("Số hóa đơn: #" + order.id() + "        Ngày: " + df.format(order.date()), fontNormal));
      String customer = order.customerId() == SalesService.WALK_IN_CUSTOMER_ID ? "Khách vãng lai"
          : order.customerName() + " - " + order.customerPhone();
      doc.add(new Paragraph("Khách hàng: " + customer, fontNormal));
      doc.add(new Paragraph("Nhân viên: " + nvl(order.employeeName()), fontNormal));
      doc.add(new Paragraph("Thanh toán: " + nvl(order.paymentMethod()), fontNormal));

      PdfPTable table = new PdfPTable(new float[] { 0.5f, 3.2f, 0.8f, 0.6f, 1.5f, 1.6f });
      table.setWidthPercentage(100);
      table.setSpacingBefore(10);
      for (String h : new String[] { "#", "Sản phẩm", "Size", "SL", "Đơn giá", "Thành tiền" }) {
        table.addCell(headCell(h));
      }
      double subtotal = 0;
      int i = 1;
      for (LineRow l : lines) {
        table.addCell(cell(String.valueOf(i++), Element.ALIGN_CENTER));
        table.addCell(cell(nvl(l.productName()), Element.ALIGN_LEFT));
        table.addCell(cell(nvl(l.sizeName()), Element.ALIGN_CENTER));
        table.addCell(cell(String.valueOf(l.quantity()), Element.ALIGN_CENTER));
        table.addCell(cell(Formatter.money(l.price()), Element.ALIGN_RIGHT));
        table.addCell(cell(Formatter.money(l.amount()), Element.ALIGN_RIGHT));
        subtotal += l.amount();
      }
      doc.add(table);

      PdfPTable sum = new PdfPTable(new float[] { 3f, 1.6f });
      sum.setWidthPercentage(60);
      sum.setHorizontalAlignment(Element.ALIGN_RIGHT);
      sum.setSpacingBefore(6);
      sumRow(sum, "Tiền hàng:", Formatter.money(subtotal), false);
      if (order.discount() > 0) {
        sumRow(sum, "Đã giảm (khuyến mãi):", Formatter.money(order.discount()), false);
      }
      if (order.pointsUsed() > 0) {
        sumRow(sum, "Dùng " + order.pointsUsed() + " điểm:",
            "-" + Formatter.money((double) order.pointsUsed() * SalesService.POINT_VALUE), false);
      }
      sumRow(sum, "TỔNG THANH TOÁN:", Formatter.money(order.total()), true);
      doc.add(sum);

      Paragraph thanks = new Paragraph("Cảm ơn quý khách và hẹn gặp lại!", fontSmall);
      thanks.setAlignment(Element.ALIGN_CENTER);
      thanks.setSpacingBefore(16);
      doc.add(thanks);
      Paragraph policy = new Paragraph("Đổi hàng trong 7 ngày khi còn nguyên tem mác và hóa đơn.", fontSmall);
      policy.setAlignment(Element.ALIGN_CENTER);
      doc.add(policy);
      doc.close(); // phải đóng tài liệu trước khi luồng file bị đóng
    } catch (IOException | DocumentException e) {
      throw new IllegalStateException("Không xuất được PDF: " + e.getMessage(), e);
    } finally {
      if (doc.isOpen()) {
        try {
          doc.close();
        } catch (RuntimeException ignored) {
          // luồng đã đóng do lỗi trước đó
        }
      }
    }
  }

  /** Xuất phiếu nhập hàng. */
  public void exportImport(int importId, String filePath) {
    ImportRow imp = ReportService.getImport(importId);
    if (imp == null) {
      throw new IllegalArgumentException("Không tìm thấy phiếu nhập #" + importId);
    }
    List<LineRow> lines = ReportService.getImportLines(importId);
    Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
    try (FileOutputStream out = new FileOutputStream(filePath)) {
      PdfWriter.getInstance(doc, out);
      doc.open();
      header(doc);
      Paragraph title = new Paragraph("PHIẾU NHẬP HÀNG", fontTitle);
      title.setAlignment(Element.ALIGN_CENTER);
      title.setSpacingAfter(8);
      doc.add(title);
      SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
      doc.add(new Paragraph("Số phiếu: #" + imp.id() + "        Ngày nhập: " + df.format(imp.date()), fontNormal));
      doc.add(new Paragraph("Nhà cung cấp: " + nvl(imp.supplierName()), fontNormal));
      doc.add(new Paragraph("Người lập phiếu: " + nvl(imp.employeeName()), fontNormal));
      if (imp.note() != null && !imp.note().isBlank()) {
        doc.add(new Paragraph("Ghi chú: " + imp.note(), fontNormal));
      }

      PdfPTable table = new PdfPTable(new float[] { 0.5f, 1f, 4f, 1f, 1f, 2f, 2f });
      table.setWidthPercentage(100);
      table.setSpacingBefore(10);
      for (String h : new String[] { "#", "Mã SP", "Sản phẩm", "Size", "SL", "Giá nhập", "Thành tiền" }) {
        table.addCell(headCell(h));
      }
      int i = 1;
      for (LineRow l : lines) {
        table.addCell(cell(String.valueOf(i++), Element.ALIGN_CENTER));
        table.addCell(cell(String.valueOf(l.productId()), Element.ALIGN_CENTER));
        table.addCell(cell(nvl(l.productName()), Element.ALIGN_LEFT));
        table.addCell(cell(nvl(l.sizeName()), Element.ALIGN_CENTER));
        table.addCell(cell(String.valueOf(l.quantity()), Element.ALIGN_CENTER));
        table.addCell(cell(Formatter.money(l.price()), Element.ALIGN_RIGHT));
        table.addCell(cell(Formatter.money(l.amount()), Element.ALIGN_RIGHT));
      }
      doc.add(table);
      Paragraph total = new Paragraph("Tổng số lượng: " + imp.totalQuantity() + "     Tổng tiền: "
          + Formatter.money(imp.total()), fontBold);
      total.setAlignment(Element.ALIGN_RIGHT);
      total.setSpacingBefore(8);
      doc.add(total);

      PdfPTable sign = new PdfPTable(2);
      sign.setWidthPercentage(100);
      sign.setSpacingBefore(30);
      sign.addCell(noBorder("Người giao hàng\n(Ký, ghi rõ họ tên)"));
      sign.addCell(noBorder("Người lập phiếu\n(Ký, ghi rõ họ tên)"));
      doc.add(sign);
      doc.close(); // phải đóng tài liệu trước khi luồng file bị đóng
    } catch (IOException | DocumentException e) {
      throw new IllegalStateException("Không xuất được PDF: " + e.getMessage(), e);
    } finally {
      if (doc.isOpen()) {
        try {
          doc.close();
        } catch (RuntimeException ignored) {
          // luồng đã đóng do lỗi trước đó
        }
      }
    }
  }

  private void header(Document doc) throws DocumentException {
    Paragraph shop = new Paragraph(SHOP_NAME, fontBold);
    shop.setAlignment(Element.ALIGN_CENTER);
    doc.add(shop);
    Paragraph addr = new Paragraph(SHOP_ADDRESS + " - ĐT: " + SHOP_PHONE, fontSmall);
    addr.setAlignment(Element.ALIGN_CENTER);
    addr.setSpacingAfter(10);
    doc.add(addr);
  }

  private PdfPCell headCell(String text) {
    PdfPCell c = new PdfPCell(new Phrase(text, fontBold));
    c.setHorizontalAlignment(Element.ALIGN_CENTER);
    c.setBackgroundColor(new BaseColor(230, 236, 245));
    c.setPadding(4);
    return c;
  }

  private PdfPCell cell(String text, int align) {
    PdfPCell c = new PdfPCell(new Phrase(text, fontNormal));
    c.setHorizontalAlignment(align);
    c.setPadding(4);
    return c;
  }

  private PdfPCell noBorder(String text) {
    PdfPCell c = new PdfPCell(new Phrase(text, fontNormal));
    c.setBorder(PdfPCell.NO_BORDER);
    c.setHorizontalAlignment(Element.ALIGN_CENTER);
    return c;
  }

  private void sumRow(PdfPTable t, String label, String value, boolean bold) {
    PdfPCell a = new PdfPCell(new Phrase(label, bold ? fontBold : fontNormal));
    a.setBorder(PdfPCell.NO_BORDER);
    a.setHorizontalAlignment(Element.ALIGN_RIGHT);
    PdfPCell b = new PdfPCell(new Phrase(value, bold ? fontBold : fontNormal));
    b.setBorder(PdfPCell.NO_BORDER);
    b.setHorizontalAlignment(Element.ALIGN_RIGHT);
    t.addCell(a);
    t.addCell(b);
  }

  private static String nvl(String s) {
    return s == null ? "" : s;
  }
}
