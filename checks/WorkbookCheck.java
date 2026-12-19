package com.attendance.tracker;

import java.io.*;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.*;

public class WorkbookCheck {
    public static void main(String[] args)throws Exception {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        Workbook.write(bytes,Arrays.asList(
            new String[]{"Student","Roll","Class","Month","Present","Absent","Late","Rate %"},
            new String[]{"=A&B <Test>","001","A","2026-12","2","1","1","75.0"}));
        int parts=0;
        boolean found=false;
        try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(bytes.toByteArray()))){
            for(ZipEntry e;(e=zip.getNextEntry())!=null;){
                parts++;
                var doc=DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new ByteArrayInputStream(zip.readAllBytes()));
                if(e.getName().endsWith("sheet1.xml")){
                    found=true;
                    var cells=doc.getElementsByTagName("c");
                    if(!cells.item(8).getTextContent().equals("=A&B <Test>")||
                       !cells.item(9).getTextContent().equals("001")||
                       doc.getElementsByTagName("f").getLength()!=0||
                       doc.getElementsByTagName("v").getLength()!=4)throw new AssertionError();
                }
            }
        }
        if(!found||parts!=5)throw new AssertionError();
    }
}
