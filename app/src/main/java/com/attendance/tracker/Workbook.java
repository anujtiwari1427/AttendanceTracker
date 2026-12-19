package com.attendance.tracker;

import java.io.*;
import java.util.List;
import java.util.zip.*;

final class Workbook {
    private static void part(ZipOutputStream z,String name,String xml)throws IOException{
        z.putNextEntry(new ZipEntry(name));
        z.write(xml.getBytes("UTF-8"));
        z.closeEntry();
    }

    static void write(OutputStream stream,List<String[]> rows)throws IOException{
        String ns="http://schemas.openxmlformats.org/";
        String rel=ns+"officeDocument/2006/relationships";
        String start="<Relationships xmlns='"+ns+"package/2006/relationships'><Relationship Id='rId1' Type='"+rel+"/";
        String end="'/></Relationships>";
        String sheet=ns+"spreadsheetml/2006/main";
        try(ZipOutputStream z=new ZipOutputStream(stream)){
            part(z,"[Content_Types].xml","<Types xmlns='"+ns+"package/2006/content-types'>"+
                "<Default Extension='rels' ContentType='application/vnd.openxmlformats-package.relationships+xml'/>"+
                "<Default Extension='xml' ContentType='application/xml'/>"+
                "<Override PartName='/xl/workbook.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml'/>"+
                "<Override PartName='/xl/worksheets/sheet1.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml'/></Types>");
            part(z,"_rels/.rels",start+"officeDocument' Target='xl/workbook.xml"+end);
            part(z,"xl/_rels/workbook.xml.rels",start+"worksheet' Target='worksheets/sheet1.xml"+end);
            part(z,"xl/workbook.xml","<workbook xmlns='"+sheet+"' xmlns:r='"+rel+"'><sheets>"+
                "<sheet name='Attendance' sheetId='1' r:id='rId1'/></sheets></workbook>");
            StringBuilder b=new StringBuilder("<worksheet xmlns='"+sheet+"'><sheetViews><sheetView workbookViewId='0'>"+
                "<pane ySplit='1' topLeftCell='A2' state='frozen'/></sheetView></sheetViews>"+
                "<cols><col min='1' max='1' width='32' customWidth='1'/><col min='2' max='8' width='16' customWidth='1'/></cols><sheetData>");
            int n=0;
            for(String[] row:rows){
                b.append("<row r='").append(++n).append("'>");
                for(int i=0;i<row.length;i++){
                    String v=row[i];
                    b.append("<c r='").append((char)('A'+i)).append(n);
                    if(n>1&&i>=4&&!v.isEmpty())b.append("'><v>").append(v).append("</v></c>");
                    else b.append("' t='inlineStr'><is><t xml:space='preserve'>")
                        .append(v.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]","").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"))
                        .append("</t></is></c>");
                }
                b.append("</row>");
            }
            part(z,"xl/worksheets/sheet1.xml",b.append("</sheetData><autoFilter ref='A1:H").append(n).append("'/></worksheet>").toString());
        }
    }
}
