package org.strotmann.immos

import org.apache.poi.hssf.usermodel.HSSFRow
import org.apache.poi.hssf.usermodel.HSSFSheet
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.poifs.filesystem.POIFSFileSystem

class BankLoadController {

    def index() { 
		render ("Bank Tabelle wird aus ExcelDatei der Bundesbank geladen")
		// öffnen ExcelDatei der Bundesbank
		POIFSFileSystem fs = new POIFSFileSystem(new FileInputStream("/vol/blz_bic.xls"));
		HSSFWorkbook bBkTab = new HSSFWorkbook(fs);
		HSSFSheet bBkSheet = bBkTab.getSheetAt(0);
		for (int i = 1; i <= bBkSheet.getLastRowNum(); i++)
		{
			HSSFRow row = bBkSheet.getRow(i);
			render ("<p>"+"BLZ="+row.getCell(0).getNumericCellValue().toString()+"</p>")
			params.bankleitzahl = row.getCell(0).getNumericCellValue().toInteger()
			params.bankname = row.getCell(2).getStringCellValue()
			params.postleitzahl = row.getCell(3).getNumericCellValue().toInteger()
			params.ort = row.getCell(4).getStringCellValue()
			params.bic = row.getCell(7)?row.getCell(7).getStringCellValue():null
			render (params)
			if(params.bic)
				try {
					def b = new Bank (params)
					if (!b.save(flush:true)) {
						b.errors.each {
							println it
							render (it)
						}
					}			
				} catch (Exception e) {
					e.printStackTrace()
				} 			
		}
		render ("Bank Tabelle wurde aus ExcelDatei der Bundesbank geladen")
	}
	
}
