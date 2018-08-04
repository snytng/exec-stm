package com.epson.astah.plugin.exec_stm;

import com.change_vision.jude.api.inf.model.IAttribute;
import com.change_vision.jude.api.inf.model.IClass;
import com.change_vision.jude.api.inf.model.IElement;

public class ClassReader {
	public static String printClass(IClass iClass) {
		String text = "";
		
		String className = iClass.getName();
		IAttribute[] ias = iClass.getAttributes();
		for (int i = 0; i < ias.length; i++) {
			IAttribute ia = ias[i];
			String aName = ia.getName();
			if(aName != null && aName.length() != 0){
				text += className + "の" + ia.getName() + " ";
			}
		}
		return text;
	}
	
	public static String printRelations(IClass iClass){
		String message = "";
		for (IElement iElement : iClass.getGeneralizations()) {
			if(RelationReader.isSupportedRelation(iElement)) {
				String rel = RelationReader.printRelation(iElement);
				if(rel != null){
					message += rel + System.lineSeparator();
				}
			}
		}
		
		for (IElement iElement : iClass.getSpecializations()) {
			if(RelationReader.isSupportedRelation(iElement)) {
				String rel = RelationReader.printRelation(iElement);
				if(rel != null){
					message += rel + System.lineSeparator();
				}
			}
		}
		
		for (IAttribute iAttr : iClass.getAttributes()) {
			if(RelationReader.isSupportedRelation(iAttr.getAssociation())) {
				String rel = RelationReader.printRelation(iAttr.getAssociation());
				if(rel != null){
					message += rel + System.lineSeparator();
				}
			}
		}
		
		return message;
	}
}
