package com.example.invoicegenerator.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.invoicegenerator.dto.InvoiceRequest;
import com.example.invoicegenerator.model.CompanyDetails;
import com.example.invoicegenerator.model.CustomerDetails;
import com.example.invoicegenerator.model.Invoice;
import com.example.invoicegenerator.model.InvoiceItems;
import com.example.invoicegenerator.repository.CompanyDetailsRepository;
import com.example.invoicegenerator.repository.CustomerDetailsRepository;
import com.example.invoicegenerator.repository.InvoiceItemsRepository;
import com.example.invoicegenerator.repository.InvoiceRepository;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class InvoiceServiceImpl implements InoviceService {
	private final CompanyDetailsRepository companyRepository;
	private final CustomerDetailsRepository customerRepository;
	private final InvoiceItemsRepository itemsRepository;
	private final InvoiceRepository invoiceRepository;

	public InvoiceServiceImpl(CompanyDetailsRepository companyRepository, CustomerDetailsRepository customerRepository,
			InvoiceItemsRepository itemsRepository, InvoiceRepository invoiceRepository) {
		this.companyRepository = companyRepository;
		this.customerRepository = customerRepository;
		this.itemsRepository = itemsRepository;
		this.invoiceRepository = invoiceRepository;
	}

	private String generateInvoiceNumber() {
		int year = LocalDate.now().getYear();
		long millis = System.currentTimeMillis();
		return "INV-" + year + millis;
	}

	private void calculateItemTotals(InvoiceItems item) {

		BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
		BigDecimal rate = item.getRate();
		BigDecimal baseAmount = rate.multiply(quantity);

		if (item.getTaxPercentage() != null) {
			BigDecimal taxAmount = baseAmount.multiply(item.getTaxPercentage()).divide(BigDecimal.valueOf(100));

			BigDecimal lineTotal = baseAmount.add(taxAmount);

			item.setTaxAmount(taxAmount);
			item.setLineTotal(lineTotal);
		} else {
			item.setTaxAmount(BigDecimal.ZERO);
		}
	}

	private void calculateInvoiceTotals(Invoice invoice, List<InvoiceItems> items) {

		BigDecimal subTotal = BigDecimal.ZERO;
		BigDecimal totalTax = BigDecimal.ZERO;

		for (InvoiceItems item : items) {

			subTotal = subTotal.add(item.getLineTotal());
			totalTax = totalTax.add(item.getTaxAmount());
		}

		invoice.setSubTotal(subTotal);
		invoice.setTaxAmount(totalTax);
		invoice.setGrandTotal(subTotal.add(totalTax));
	}

	@Transactional
	public Invoice createInvoice(InvoiceRequest request) {

		CompanyDetails company = companyRepository.save(request.getCompanyDetails());

		CustomerDetails customer = customerRepository.save(request.getCustomerDetails());

		List<InvoiceItems> items = request.getItems();

		for (InvoiceItems item : items) {
			calculateItemTotals(item);
		}

		Invoice invoice = new Invoice();
		invoice.setInvoiceNumber(generateInvoiceNumber());
		invoice.setInvoiceDate(LocalDate.now());

		invoice.setCompanyDetails(company);
		invoice.setCustomerDetails(customer);
		invoice.setItems(items);

		calculateInvoiceTotals(invoice, items);

		return invoiceRepository.save(invoice);
	}

	public Invoice getInvoiceById(String id) {
		return invoiceRepository.findById(id).orElseThrow();
	}

	public Invoice updateInvoice(String invoiceId, InvoiceRequest request) {
		Invoice invoice;

		if (invoiceId != null) {
			invoice = invoiceRepository.findById(invoiceId).orElse(null);

		} else {
			invoice = new Invoice();
			invoice.setInvoiceNumber(generateInvoiceNumber());
			invoice.setInvoiceDate(LocalDate.now());
		}

		CompanyDetails company = invoice.getCompanyDetails();
		CompanyDetails companyFromRequest = request.getCompanyDetails();
		company.setCompanyName(companyFromRequest.getName());
		company.setCompanyAddress(companyFromRequest.getCompanyAddress());
		company.setCompanyEmail(companyFromRequest.getCompanyEmail());
		company.setCompanyPhone(companyFromRequest.getCompanyPhone());

		CustomerDetails customer = invoice.getCustomerDetails();
		CustomerDetails customerFromRequest = request.getCustomerDetails();
		customer.setCustomerName(customerFromRequest.getCustomerName());
		customer.setCustomerAddress(customerFromRequest.getCustomerAddress());
		customer.setCustomerEmail(customerFromRequest.getCustomerEmail());

		List<InvoiceItems> items = request.getItems();
		for (InvoiceItems item : items) {
			calculateItemTotals(item);
		}
		invoice.setItems(items);

		calculateInvoiceTotals(invoice, items);

		return invoiceRepository.save(invoice);
	}

	public void deleteInvoice(String id) {
		Invoice deleteInvoice = invoiceRepository.findById(id).orElse(null);

		invoiceRepository.delete(deleteInvoice);
	}

	public byte[] generateInvoicePdf(Invoice invoice) {

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

			Document document = new Document();
			PdfWriter.getInstance(document, baos);

			document.open();

			Paragraph title = new Paragraph("INVOICE");
			title.setAlignment(Element.ALIGN_CENTER);
			document.add(title);
			document.add(Chunk.NEWLINE);

			document.add(new Paragraph("Invoice Number: " + invoice.getInvoiceNumber()));
			document.add(new Paragraph("Invoice Date: " + invoice.getInvoiceDate()));
			document.add(Chunk.NEWLINE);

			document.add(new Paragraph("Company Details"));
			document.add(new Paragraph(invoice.getCompanyDetails().getName()));
			document.add(new Paragraph(invoice.getCompanyDetails().getCompanyAddress()));
			document.add(new Paragraph(invoice.getCompanyDetails().getCompanyEmail()));
			document.add(new Paragraph(invoice.getCompanyDetails().getCompanyPhone()));
			document.add(Chunk.NEWLINE);

			document.add(new Paragraph("Customer Details"));
			document.add(new Paragraph(invoice.getCustomerDetails().getCustomerName()));
			document.add(new Paragraph(invoice.getCustomerDetails().getCompanyName()));
			document.add(new Paragraph(invoice.getCustomerDetails().getCustomerEmail()));
			document.add(new Paragraph(invoice.getCustomerDetails().getCustomerAddress()));
			document.add(Chunk.NEWLINE);

			PdfPTable table = new PdfPTable(6);
			table.setWidthPercentage(100);

			table.addCell("Description");
			table.addCell("Quantity");
			table.addCell("Rate");
			table.addCell("Tax %");
			table.addCell("Tax Amount");
			table.addCell("Total");

			BigDecimal subTotal = BigDecimal.ZERO;
			BigDecimal taxTotal = BigDecimal.ZERO;

			for (InvoiceItems item : invoice.getItems()) {
				BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
				BigDecimal rate = item.getRate();
				BigDecimal baseAmount = rate.multiply(quantity);

				if (item.getTaxPercentage() != null) {
					BigDecimal taxAmount = baseAmount.multiply(item.getTaxPercentage()).divide(BigDecimal.valueOf(100));

					BigDecimal lineTotal = baseAmount.add(taxAmount);

					item.setTaxAmount(taxAmount);
					item.setLineTotal(lineTotal);

					subTotal = subTotal.add(lineTotal);
					taxTotal = taxTotal.add(taxAmount);

					invoice.setSubTotal(subTotal);
					invoice.setTaxAmount(taxTotal);
					invoice.setGrandTotal(subTotal.add(taxTotal));
				} else {
					item.setTaxAmount(BigDecimal.ZERO);
				}

				table.addCell(item.getDescription());
				table.addCell(String.valueOf(item.getQuantity()));
				table.addCell(item.getRate().toString());
				table.addCell(item.getTaxPercentage().toString());
				table.addCell(item.getTaxAmount().toString());
				table.addCell(item.getLineTotal().toString());
			}
			document.add(table);
			document.add(Chunk.NEWLINE);

			PdfPTable totalsTable = new PdfPTable(2);
			totalsTable.setWidthPercentage(40);
			totalsTable.setHorizontalAlignment(Element.ALIGN_RIGHT);

			totalsTable.addCell(new PdfPCell(new Phrase("Subtotal")));
			totalsTable.addCell(new PdfPCell(new Phrase(invoice.getSubTotal().toString())));

			totalsTable.addCell(new PdfPCell(new Phrase("Tax Total")));
			totalsTable.addCell(new PdfPCell(new Phrase(invoice.getTaxAmount().toString())));

			totalsTable.addCell(new PdfPCell(new Phrase("Grand Total")));
			totalsTable.addCell(new PdfPCell(new Phrase(invoice.getGrandTotal().toString())));
			
			document.add(totalsTable);

			document.close();

			return baos.toByteArray();
		
		} catch (Exception e) {
			throw new RuntimeException("PDF generation failed", e);
		}
	}
}