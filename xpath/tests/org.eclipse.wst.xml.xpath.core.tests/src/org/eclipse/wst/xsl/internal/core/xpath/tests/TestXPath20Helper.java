/*******************************************************************************
 * Copyright (c) 2011, 2017 Jesper Steen Moller and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 *     Jesper Steen Moller - bug 348737 - initial API and implementation
 *******************************************************************************/
package org.eclipse.wst.xsl.internal.core.xpath.tests;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;

import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

import junit.framework.TestCase;

import org.eclipse.wst.xml.xpath.core.util.XPath20Helper;
import org.w3c.dom.Attr;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class TestXPath20Helper extends TestCase {

	private static final NamespaceContext TEST_NAMESPACE_CONTEXT = new NamespaceContext() {
		@Override
		public Iterator<String> getPrefixes(String namespaceURI) {
			return "urn:test".equals(namespaceURI)
					? Arrays.asList(XMLConstants.DEFAULT_NS_PREFIX, "p").iterator()
					: Collections.emptyIterator();
		}

		@Override
		public String getPrefix(String namespaceURI) {
			return "urn:test".equals(namespaceURI) ? XMLConstants.DEFAULT_NS_PREFIX : null;
		}

		@Override
		public String getNamespaceURI(String prefix) {
			return XMLConstants.DEFAULT_NS_PREFIX.equals(prefix) || "p".equals(prefix)
					? "urn:test" : XMLConstants.NULL_NS_URI;
		}
	};

	public void testInvalidXPath() {
		try {
			XPath20Helper.compile("starts-with('123', '123', '123)");
			fail("Compiled successfully");
		} catch (XPathExpressionException ex) {
			
		}
	}
	
	public void testValidXPath() throws Exception {
		try {
		   XPath20Helper.compile("concat('123', '123')");
		} catch (XPathExpressionException ex) {
			fail("Failed to compile.");
			throw new Exception(ex.getMessage());
		}
	}
	

	public void testEvalXPathWithoutNamespaceContext() throws Exception {
		XPath20Helper.XPath2Engine engine = new XPath20Helper.XPath2Engine();
		Document document = createDOMImpl().createDocument(null, "test", null);

		engine.parse("/test");

		assertEquals(1, engine.execute(document).getLength());
	}

	public void testEvalXPathAfterClearingNamespaceContext() throws Exception {
		XPath20Helper.XPath2Engine engine = new XPath20Helper.XPath2Engine();
		engine.setNamespaceContext(TEST_NAMESPACE_CONTEXT);
		engine.parse("/p:test");
		engine.setNamespaceContext(null);

		Document document = createDOMImpl().createDocument(null, "test", null);
		engine.parse("/test");
		assertEquals(1, engine.execute(document).getLength());
		try {
			engine.parse("/p:test");
			fail("Accepted a prefix from the cleared namespace context");
		} catch (XPathExpressionException expected) {
			assertFalse(engine.isValid());
		}
	}

	public void testEvalXPath() throws Exception {
		try {
		    XPath20Helper.XPath2Engine xpath2Engine = new XPath20Helper.XPath2Engine();
		    xpath2Engine.setNamespaceContext(TEST_NAMESPACE_CONTEXT);
		    xpath2Engine.parse("//testNode1");

			DOMImplementation domImpl = createDOMImpl();
			Document document = domImpl.createDocument("urn:test", "test", null);
			Element rootelem = document.getDocumentElement();
			Element elem1 = document.createElementNS("urn:test", "testNode1");
			Element elem2 = document.createElementNS("urn:test", "testNode1");
			rootelem.appendChild(elem1);
			rootelem.appendChild(elem2);
			Attr attribute = document.createAttribute("attr");
			attribute.setValue("some value");
			elem2.setAttributeNode(attribute);

			assertEquals(2, xpath2Engine.execute(document).getLength());
		} catch (XPathExpressionException ex) {
			fail("Failed to compile.");
			throw new Exception(ex.getMessage());
		}
	}

	private DOMImplementation createDOMImpl()
			throws ParserConfigurationException {
		DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = documentFactory.newDocumentBuilder();
		DOMImplementation domImpl =  builder.getDOMImplementation();
		return domImpl;
	}

}
