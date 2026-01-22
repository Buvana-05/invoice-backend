package com.example.invoicegenerator.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.invoicegenerator.dto.InvoiceRequest;
import com.example.invoicegenerator.dto.InvoiceResponse;
import com.example.invoicegenerator.model.Invoice;
import com.example.invoicegenerator.service.InoviceService;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

	private final InoviceService invoiceService;

	public InvoiceController(InoviceService invoiceService) {
		this.invoiceService = invoiceService;
	}

	@PostMapping
	public ResponseEntity<InvoiceResponse> createInvoice(@RequestBody InvoiceRequest request) {
		Invoice invoice = invoiceService.createInvoice(request);

		InvoiceResponse response = new InvoiceResponse();
		response.setInvoiceId(invoice.getId());
		response.setInvoiceNumber(invoice.getInvoiceNumber());
		response.setGrandTotal(invoice.getGrandTotal());

		return ResponseEntity.ok(response);
	}

	@GetMapping("/get/{id}")
	public ResponseEntity<Invoice> getInvoiceById(@PathVariable String id) {
		Invoice getInvoice = invoiceService.getInvoiceById(id);
		if (getInvoice != null)
			return ResponseEntity.ok(getInvoice);
		return ResponseEntity.notFound().build();
	}

	@PutMapping("/update/{id}")
	public InvoiceResponse updateInvoice(@PathVariable String id, @RequestBody InvoiceRequest request) {
		Invoice updateInvoice = invoiceService.updateInvoice(id, request);

		InvoiceResponse response = new InvoiceResponse();
		response.setInvoiceId(updateInvoice.getId());
		response.setInvoiceNumber(updateInvoice.getInvoiceNumber());
		response.setGrandTotal(updateInvoice.getGrandTotal());

		return response;
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteInvoice(@PathVariable String id) {
		invoiceService.deleteInvoice(id);
		return ResponseEntity.ok("Deleted");
	}

	@GetMapping("/generatepdf/{id}")
	public ResponseEntity<byte[]> generateInvoicePdf(@PathVariable String id) {
		Invoice invoice = invoiceService.getInvoiceById(id);
		byte[] pdfBytes = invoiceService.generateInvoicePdf(invoice);
		return ResponseEntity.ok().header("Content-Type", "application/pdf")
				.header("Content-Disposition", "attachment; filename=invoice-" + invoice.getInvoiceNumber() + ".pdf")
				.body(pdfBytes);
	}
}