package com.epson.util;

import static org.junit.Assert.*;

import java.util.List;

import org.junit.Test;

public class testTreeNode {

	@Test
	public void testNoRoot() {
		TreeNode<String> tn = new TreeNode<String>();
		assertEquals(tn.subNodeSize(),0);
		assertEquals(tn.getValue(),null);
		assertEquals(tn.getParent(),null);
	}
	
	@Test
	public void testRootAndChild() {
		TreeNode<String> tn = new TreeNode<String>("root");
		assertEquals(tn.subNodeSize(),0);

		TreeNode<String> child = tn.addSubValue("test");
		assertEquals(tn.subNodeSize(),1);
		assertEquals(child.subNodeSize(),0);	
	}
	
	@Test
	public void testRemove() {
		TreeNode<String> tn = new TreeNode<String>("root");
		assertEquals(tn.subNodeSize(),0);

		TreeNode<String> child = tn.addSubValue("test");
		assertEquals(tn.subNodeSize(),1);
		assertEquals(child.subNodeSize(),0);	

		tn.removeSubNodes();
		assertEquals(tn.subNodeSize(),0);
	}

	@Test
	public void testReplace() {
		TreeNode<String> tn = new TreeNode<String>("root");
		assertEquals(tn.subNodeSize(),0);

		TreeNode<String> child = tn.addSubValue("test");
		assertEquals(tn.subNodeSize(),1);
		assertEquals(child.subNodeSize(),0);	

		//tn.printTree();
		assertEquals(child.getValue(), "test");	
		
		child.replaceNode("test2");
		assertEquals(tn.subNodeSize(),1);

		//tn.printTree();
		assertEquals(child.getValue(), "test2");	

	}

	@Test
	public void testClone() {
		TreeNode<String> tn = new TreeNode<String>("root");
		TreeNode<String> child = tn.addSubValue("test");

		//tn.printTree();
		
		TreeNode<String> tnclone = tn.clone();

		//tnclone.printTree();
		assertEquals(tnclone.subNodeSize(),tn.subNodeSize());

		tn.removeSubNodes();
		assertEquals(tn.subNodeSize(),0);
		assertEquals(tnclone.subNodeSize(),1);
	}
	

	@Test
	public void testNumberOfNodes() {
		TreeNode<String> root   = new TreeNode<String>("root");
		TreeNode<String> sub1   = root.addSubValue( " sub1");
		TreeNode<String> sub11  = sub1.addSubValue( "  sub11");
		TreeNode<String> sub111 = sub11.addSubValue("   sub111");
		TreeNode<String> sub112 = sub11.addSubValue("   sub112");
		TreeNode<String> sub12  = sub1.addSubValue( "  sub12");
		TreeNode<String> sub121 = sub12.addSubValue("   sub121");
		TreeNode<String> sub2   = root.addSubValue( " sub2");
		TreeNode<String> sub21  = sub2.addSubValue( "  sub21");
		TreeNode<String> sub22  = sub2.addSubValue( "  sub22");
		TreeNode<String> sub23  = sub2.addSubValue( "  sub23");

		assertEquals(root.subNodeSize(), 2);
		assertEquals(sub1.subNodeSize(), 2);
		assertEquals(sub11.subNodeSize(), 2);
		assertEquals(sub111.subNodeSize(), 0);
		assertEquals(sub112.subNodeSize(), 0);
		assertEquals(sub12.subNodeSize(), 1);
		assertEquals(sub2.subNodeSize(), 3);
	
	}
	
	@Test
	public void testGetAllNodes() {
		TreeNode<String> root   = new TreeNode<String>("root");
		TreeNode<String> sub1   = root.addSubValue( " sub1");
		TreeNode<String> sub11  = sub1.addSubValue( "  sub11");
		TreeNode<String> sub111 = sub11.addSubValue("   sub111");
		TreeNode<String> sub112 = sub11.addSubValue("   sub112");
		TreeNode<String> sub12  = sub1.addSubValue( "  sub12");
		TreeNode<String> sub121 = sub12.addSubValue("   sub121");
		TreeNode<String> sub2   = root.addSubValue( " sub2");
		TreeNode<String> sub21  = sub2.addSubValue( "  sub21");
		TreeNode<String> sub22  = sub2.addSubValue( "  sub22");
		TreeNode<String> sub23  = sub2.addSubValue( "  sub23");

		List<TreeNode<String>> list = root.getAllNodes();

		/*
		for(int i = 0; i < list.size(); i++){
			System.out.println("list=" + list.get(i)); 			
		}
		*/
		
		assertEquals(list.get(0).getValue(), "   sub111");
		assertEquals(list.get(1).getValue(), "   sub112");
		assertEquals(list.get(2).getValue(), "  sub11");
		assertEquals(list.get(3).getValue(), "   sub121");
		assertEquals(list.get(4).getValue(), "  sub12");
		assertEquals(list.get(5).getValue(), " sub1");
		assertEquals(list.get(6).getValue(), "  sub21");
		assertEquals(list.get(7).getValue(), "  sub22");
		assertEquals(list.get(8).getValue(), "  sub23");
		assertEquals(list.get(9).getValue(), " sub2");
		assertEquals(list.get(10).getValue(),"root");
		
	}

	@Test
	public void testOneLineNodes() {
		TreeNode<String> root    = new TreeNode<String>("root");
		TreeNode<String> sub1    = root.addSubValue(  " sub1");
		TreeNode<String> sub11   = sub1.addSubValue(  "  sub11");
		TreeNode<String> sub111  = sub11.addSubValue( "   sub111");
		TreeNode<String> sub1111 = sub111.addSubValue("    sub1111");

		List<TreeNode<String>> list = root.getAllNodes();

		assertEquals(list.get(0).getValue(), "    sub1111");
		assertEquals(list.get(1).getValue(), "   sub111");
		assertEquals(list.get(2).getValue(), "  sub11");
		assertEquals(list.get(3).getValue(), " sub1");
		assertEquals(list.get(4).getValue(), "root");
		
	}

	@Test
	public void testGetAll() {
		TreeNode<String> root   = new TreeNode<String>("root");
		TreeNode<String> sub1   = root.addSubValue( " sub1");
		TreeNode<String> sub11  = sub1.addSubValue( "  sub11");
		TreeNode<String> sub111 = sub11.addSubValue("   sub111");
		TreeNode<String> sub112 = sub11.addSubValue("   sub112");
		TreeNode<String> sub12  = sub1.addSubValue( "  sub12");
		TreeNode<String> sub121 = sub12.addSubValue("   sub121");
		TreeNode<String> sub2   = root.addSubValue( " sub2");
		TreeNode<String> sub21  = sub2.addSubValue( "  sub21");
		TreeNode<String> sub22  = sub2.addSubValue( "  sub22");
		TreeNode<String> sub23  = sub2.addSubValue( "  sub23");

		List<String> list = root.getAllValues();

		assertEquals(list.get(0), "   sub111");
		assertEquals(list.get(1), "   sub112");
		assertEquals(list.get(2), "  sub11");
		assertEquals(list.get(3), "   sub121");
		assertEquals(list.get(4), "  sub12");
		assertEquals(list.get(5), " sub1");
		assertEquals(list.get(6), "  sub21");
		assertEquals(list.get(7), "  sub22");
		assertEquals(list.get(8), "  sub23");
		assertEquals(list.get(9), " sub2");
		assertEquals(list.get(10),"root");
		
	}
	
}
