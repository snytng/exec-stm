package com.epson.astah.plugin.exec_stm;

import static org.junit.Assert.*;

import java.io.File;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.model.IDiagram;
import com.change_vision.jude.api.inf.model.IModel;
import com.change_vision.jude.api.inf.model.IStateMachine;
import com.change_vision.jude.api.inf.model.IStateMachineDiagram;
import com.change_vision.jude.api.inf.model.IVertex;
import com.change_vision.jude.api.inf.project.ProjectAccessor;

public class testExecStateMachine {

	// プロジェクトアクセサの取得
	private ProjectAccessor projectAccessor = null;

	// ダイアグラムを取得
	private IDiagram getDiagram(String name){
		IDiagram diagram = null;
		// モデルの取得
		IModel parent;
		try {
			parent = projectAccessor.getProject();
			IDiagram[] diagrams = parent.getDiagrams();
			for(IDiagram d : diagrams){
				if(d.getName().equals(name)){
					diagram = d;
					break;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return diagram;
	}

	@Before
	public void setUp() throws Exception {
		System.out.println("@Before");

		if(projectAccessor != null){
			return;
		}

		String PROJECT_PATH = "testExecStateMachine.asta";

		try {
			// プロジェクトアクセッサー
			projectAccessor = AstahAPI.getAstahAPI().getProjectAccessor();

			// プロジェクトアクセサにプロジェクトを指定
			if (new File(PROJECT_PATH).exists()) {
				System.out.println(PROJECT_PATH + " を開きます");
				projectAccessor.open(PROJECT_PATH, true);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}


	}

	@After
	public void tearDown() throws Exception {
		System.out.println("@After");
	}

	@Test
	public void test01状態数取得() {
		System.out.println("test01状態数取得");
		IDiagram diagram = getDiagram("test01");
		IStateMachine sm = ((IStateMachineDiagram)diagram).getStateMachine();

		ExecStateMachine esm = new ExecStateMachine(sm);
		esm.init();

		assertTrue(esm.getAllVerticies().size() == 4);

		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態1")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態1.1")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態2")).length == 1);
	}
	
	@Test
	public void testAnd状態数取得() {
		System.out.println("test状態数取得");
		IDiagram diagram = getDiagram("testAnd01");
		IStateMachine sm = ((IStateMachineDiagram)diagram).getStateMachine();

		ExecStateMachine esm = new ExecStateMachine(sm);
		esm.init();

		assertTrue(esm.getAllVerticies().size() == 12);
		
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態0")).length == 3);
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態1")) == esm.getVertexOf("状態0"));
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態4")) == esm.getVertexOf("状態0"));
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態11")) == esm.getVertexOf("状態0"));
		
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態1")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態2")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態3")).length == 1);

		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態4")).length == 2);
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態5")) == esm.getVertexOf("状態4"));
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態6")) == esm.getVertexOf("状態4"));
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態9")) == esm.getVertexOf("状態4"));
		assertTrue(esm.getParentVertex(esm.getVertexOf("状態10")) == esm.getVertexOf("状態4"));
		
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態6")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態7")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態8")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態9")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態10")).length == 1);
		assertTrue(esm.getRegionVertices(esm.getVertexOf("状態11")).length == 1);
	}



}
