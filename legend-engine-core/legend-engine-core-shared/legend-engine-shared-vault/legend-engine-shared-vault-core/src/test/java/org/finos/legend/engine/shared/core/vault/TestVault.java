// Copyright 2026 Goldman Sachs
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package org.finos.legend.engine.shared.core.vault;

import org.junit.Assert;
import org.junit.Test;

import java.util.Properties;

public class TestVault
{
    @Test
    public void testPropertiesVaultImplementation()
    {
        Properties props = new Properties();
        props.setProperty("db.password", "secret123");
        props.setProperty("api.key", "key-abc");
        PropertiesVaultImplementation impl = new PropertiesVaultImplementation(props);

        Assert.assertEquals("secret123", impl.getValue("db.password"));
        Assert.assertEquals("key-abc", impl.getValue("api.key"));
        Assert.assertNull(impl.getValue("nonexistent"));
        Assert.assertTrue(impl.hasValue("db.password"));
        Assert.assertFalse(impl.hasValue("nonexistent"));
    }

    @Test
    public void testTestVaultImplementationBasic()
    {
        TestVaultImplementation impl = new TestVaultImplementation();
        impl.setValue("key1", "value1");

        Assert.assertEquals("value1", impl.getValue("key1"));
        Assert.assertNull(impl.getValue("key2"));
        Assert.assertTrue(impl.hasValue("key1"));
        Assert.assertFalse(impl.hasValue("key2"));
    }

    @Test
    public void testTestVaultImplementationWithValue()
    {
        TestVaultImplementation impl = new TestVaultImplementation()
                .withValue("a", "1")
                .withValue("b", "2");

        Assert.assertEquals("1", impl.getValue("a"));
        Assert.assertEquals("2", impl.getValue("b"));
    }

    @Test
    public void testTestVaultImplementationOverwrite()
    {
        TestVaultImplementation impl = new TestVaultImplementation();
        impl.setValue("key", "original");
        Assert.assertEquals("original", impl.getValue("key"));
        impl.setValue("key", "updated");
        Assert.assertEquals("updated", impl.getValue("key"));
    }

    @Test
    public void testVaultRegisterAndGetValue()
    {
        TestVaultImplementation impl = new TestVaultImplementation()
                .withValue("secret", "mySecret");
        Vault.INSTANCE.registerImplementation(impl);
        try
        {
            Assert.assertEquals("mySecret", Vault.INSTANCE.getValue("secret"));
            Assert.assertTrue(Vault.INSTANCE.hasValue("secret"));
        }
        finally
        {
            Vault.INSTANCE.unregisterImplementation(impl);
        }
    }

    @Test
    public void testVaultUnregister()
    {
        TestVaultImplementation impl = new TestVaultImplementation()
                .withValue("key", "val");
        Vault.INSTANCE.registerImplementation(impl);
        Assert.assertTrue(Vault.INSTANCE.hasValue("key"));

        Vault.INSTANCE.unregisterImplementation(impl);
        Assert.assertFalse(Vault.INSTANCE.hasValue("key"));
        Assert.assertNull(Vault.INSTANCE.getValue("key"));
    }

    @Test
    public void testVaultReturnsNullForMissingKey()
    {
        Assert.assertNull(Vault.INSTANCE.getValue("nonexistent_key_12345"));
        Assert.assertFalse(Vault.INSTANCE.hasValue("nonexistent_key_12345"));
    }

    @Test
    public void testVaultMultipleImplementations()
    {
        TestVaultImplementation impl1 = new TestVaultImplementation()
                .withValue("shared", "from_impl1")
                .withValue("only1", "val1");
        TestVaultImplementation impl2 = new TestVaultImplementation()
                .withValue("shared", "from_impl2")
                .withValue("only2", "val2");

        Vault.INSTANCE.registerImplementation(impl1);
        Vault.INSTANCE.registerImplementation(impl2);
        try
        {
            Assert.assertEquals("from_impl2", Vault.INSTANCE.getValue("shared"));
            Assert.assertEquals("val1", Vault.INSTANCE.getValue("only1"));
            Assert.assertEquals("val2", Vault.INSTANCE.getValue("only2"));
            Assert.assertTrue(Vault.INSTANCE.hasValue("shared"));
            Assert.assertTrue(Vault.INSTANCE.hasValue("only1"));
            Assert.assertTrue(Vault.INSTANCE.hasValue("only2"));
        }
        finally
        {
            Vault.INSTANCE.unregisterImplementation(impl1);
            Vault.INSTANCE.unregisterImplementation(impl2);
        }
    }

    @Test
    public void testVaultWithPropertiesImplementation()
    {
        Properties props = new Properties();
        props.setProperty("prop.key", "prop.value");
        PropertiesVaultImplementation impl = new PropertiesVaultImplementation(props);

        Vault.INSTANCE.registerImplementation(impl);
        try
        {
            Assert.assertEquals("prop.value", Vault.INSTANCE.getValue("prop.key"));
            Assert.assertTrue(Vault.INSTANCE.hasValue("prop.key"));
        }
        finally
        {
            Vault.INSTANCE.unregisterImplementation(impl);
        }
    }

    @Test
    public void testPropertiesVaultEmptyProperties()
    {
        Properties props = new Properties();
        PropertiesVaultImplementation impl = new PropertiesVaultImplementation(props);

        Assert.assertNull(impl.getValue("any"));
        Assert.assertFalse(impl.hasValue("any"));
    }
}
