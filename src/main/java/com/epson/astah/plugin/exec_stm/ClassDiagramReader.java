package com.epson.astah.plugin.exec_stm;

import java.util.Vector;

import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.exception.ProjectNotFoundException;
import com.change_vision.jude.api.inf.model.IClass;
import com.change_vision.jude.api.inf.model.IClassDiagram;
import com.change_vision.jude.api.inf.model.IDiagram;
import com.change_vision.jude.api.inf.model.IModel;
import com.change_vision.jude.api.inf.model.INamedElement;
import com.change_vision.jude.api.inf.model.IPackage;
import com.change_vision.jude.api.inf.presentation.IPresentation;
import com.change_vision.jude.api.inf.project.ProjectAccessor;

/**
 * クラス図の関連名を読み上げる
 */
public class ClassDiagramReader {
	
	private IClassDiagram diagram = null;
	
	public ClassDiagramReader(IClassDiagram diagram){
		this.diagram = diagram;
	}
    
	public static Vector<String> readClassDiagramInProject() throws ProjectNotFoundException,ClassNotFoundException {
		ProjectAccessor projectAccessor = AstahAPI.getAstahAPI().getProjectAccessor();
		IModel iCurrentProject = projectAccessor.getProject();
		return readClassDiagramInPackage(iCurrentProject);
	}

	private static Vector<String> readClassDiagramInPackage(IPackage iPackage) {
		Vector<String> classInfoInEachDiagram = new Vector<String>();
        //classInfoInEachDiagram.add("[パッケージ名: " + iPackage.getFullName(".")+"]");

		// パッケージのダイアグラムを表示
        IDiagram[] iDiagrams = iPackage.getDiagrams();
        for (int i = 0; i < iDiagrams.length; i++){
        	IDiagram iDiagram = iDiagrams[i];
        	if(iDiagram instanceof IClassDiagram){
        		classInfoInEachDiagram.addAll(new ClassDiagramReader((IClassDiagram)iDiagram).read());
        	}
        }

        // 子パッケージの要素（クラスやパッケージ）を表示
        INamedElement[] iNamedElements = iPackage.getOwnedElements();
        for (int i = 0; i < iNamedElements.length; i++) {
        	if (iNamedElements[i] instanceof IPackage) {
                IPackage iChildPackage = (IPackage) iNamedElements[i];
            	classInfoInEachDiagram.addAll(readClassDiagramInPackage(iChildPackage));
            }
        }
        
        return classInfoInEachDiagram;
    }
	
	public int getNumberOfClasses() {
		int noc = 0;

		try {
			IPresentation[] iPresentations = diagram.getPresentations();
			for(int j = 0; j < iPresentations.length; j++){
				IPresentation iPresentation = iPresentations[j];
				if(iPresentation.getModel() instanceof IClass){
					noc++;
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}

		return noc;
	}

	public Vector<String> read() {
		Vector<String> classInfoInClassDiagram = new Vector<String>();
		classInfoInClassDiagram.add("["+diagram.getFullName(".")+"]クラス図を読み上げます");
		try {
			IPresentation[] iPresentations = diagram.getPresentations();
	
			// 関連読み上げ
			for(int j = 0; j < iPresentations.length; j++){
				IPresentation iPresentation = iPresentations[j];
				String relation = RelationReader.printRelation(iPresentation.getModel());
				if(relation != null){
					classInfoInClassDiagram.add(relation);
				}
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		return classInfoInClassDiagram;
	}
}
