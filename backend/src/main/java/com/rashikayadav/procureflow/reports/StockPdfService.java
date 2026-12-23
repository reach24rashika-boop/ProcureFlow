package com.rashikayadav.procureflow.reports;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
@Service public class StockPdfService{
 private final InventoryReportService reports;public StockPdfService(InventoryReportService reports){this.reports=reports;}
 public byte[] generate() throws IOException{List<StockReportRow> rows=reports.stock();try(PDDocument doc=new PDDocument();ByteArrayOutputStream output=new ByteArrayOutputStream()){
  int index=0;do{PDPage page=new PDPage(PDRectangle.LETTER);doc.addPage(page);try(PDPageContentStream stream=new PDPageContentStream(doc,page)){stream.beginText();stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),16);stream.newLineAtOffset(44,748);stream.showText("ProcureFlow - Stock and Reorder Report");stream.endText();stream.beginText();stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),9);stream.newLineAtOffset(44,730);stream.showText("Generated: "+Instant.now());stream.endText();float y=700;String[] headings={"SKU","Product","Unit","On hand","Reorder","Flag"};float[] xs={44,142,370,425,485,550};for(int i=0;i<headings.length;i++){write(stream,headings[i],xs[i],y,true);}y-=18;
   for(int n=0;n<34&&index<rows.size();n++,index++,y-=17){StockReportRow r=rows.get(index);write(stream,clean(r.sku(),18),xs[0],y,false);write(stream,clean(r.name(),40),xs[1],y,false);write(stream,clean(r.unit(),8),xs[2],y,false);write(stream,Long.toString(r.onHand()),xs[3],y,false);write(stream,Long.toString(r.reorderPoint()),xs[4],y,false);write(stream,r.reorderRequired()?"REORDER":"OK",xs[5],y,false);}
   stream.moveTo(44,714);stream.lineTo(568,714);stream.stroke();stream.beginText();stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),8);stream.newLineAtOffset(44,32);stream.showText("Page "+doc.getNumberOfPages()+" | Synthetic/internal operational data");stream.endText();}}
  while(index<rows.size());doc.save(output);return output.toByteArray();}}
 private void write(PDPageContentStream s,String value,float x,float y,boolean bold)throws IOException{s.beginText();s.setFont(new PDType1Font(bold?Standard14Fonts.FontName.HELVETICA_BOLD:Standard14Fonts.FontName.HELVETICA),8);s.newLineAtOffset(x,y);s.showText(value);s.endText();}
 private String clean(String s,int max){String ascii=s==null?"":s.replaceAll("[^\\x20-\\x7E]","?");return ascii.length()>max?ascii.substring(0,max-1)+".":ascii;}
}
