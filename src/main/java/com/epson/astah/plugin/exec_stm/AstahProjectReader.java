package com.epson.astah.plugin.exec_stm;

import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.exception.ProjectNotFoundException;
import com.change_vision.jude.api.inf.model.IClass;
import com.change_vision.jude.api.inf.model.IClassDiagram;
import com.change_vision.jude.api.inf.model.IDiagram;
import com.change_vision.jude.api.inf.model.INamedElement;
import com.change_vision.jude.api.inf.presentation.IPresentation;
import com.change_vision.jude.api.inf.project.ProjectAccessor;

public class AstahProjectReader {
	public AstahProjectReader(){
	}

	public static int getNumberOfDiagrams() throws ProjectNotFoundException,ClassNotFoundException {
		return getNumberOfDiagrams(IDiagram.class).length;
	}

	public static int getNumberOfClasses() throws ProjectNotFoundException,ClassNotFoundException {
		return getNumberOfDiagrams(IClass.class).length;
	}

	private static INamedElement[] getNumberOfDiagrams(Class c) throws ProjectNotFoundException,ClassNotFoundException {
		ProjectAccessor projectAccessor = AstahAPI.getAstahAPI().getProjectAccessor();
		return projectAccessor.findElements(c);
	}
	
	public static IDiagram findDiagramsByID(String id) throws ProjectNotFoundException, ClassNotFoundException{
		ProjectAccessor projectAccessor = AstahAPI.getAstahAPI().getProjectAccessor();
		INamedElement[] diagrams  = projectAccessor.findElements(IDiagram.class);
		for(INamedElement diagram: diagrams){
			if(diagram.getId().equals(id)){
				return (IDiagram)diagram;
			}
		}
		return null;
	}

	public static INamedElement findNamedElementsByID(String id) throws ProjectNotFoundException, ClassNotFoundException{
		ProjectAccessor projectAccessor = AstahAPI.getAstahAPI().getProjectAccessor();
		INamedElement[] elements  = projectAccessor.findElements(INamedElement.class);
		for(INamedElement element: elements){
			if(element.getId().equals(id)){
				return (INamedElement)element;
			}
		}
		return null;
	}

}
