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

package org.finos.legend.engine.shared.core.collectionsExtensions;

import org.junit.Assert;
import org.junit.Test;

public class TestDoubleStrategyHashMap
{
    @Test
    public void testDoubleHashingStrategyBasic()
    {
        DoubleHashingStrategy<String, Integer> strategy = new DoubleHashingStrategy<>(
                String::hashCode,
                String::equals,
                (Integer n) -> n.hashCode(),
                (str, num) -> str.equals(String.valueOf(num))
        );

        Assert.assertEquals("hello".hashCode(), strategy.computeHashCode("hello"));
        Assert.assertTrue(strategy.equals("abc", "abc"));
        Assert.assertFalse(strategy.equals("abc", "def"));
        Assert.assertEquals(Integer.hashCode(42), strategy.computeSecondKeyHashCode(42));
        Assert.assertTrue(strategy.heterogeneousEquals("42", 42));
        Assert.assertFalse(strategy.heterogeneousEquals("99", 42));
    }

    @Test
    public void testDoubleHashingStrategySwitchSecondKey()
    {
        DoubleHashingStrategy<String, Integer> strategy = new DoubleHashingStrategy<>(
                String::hashCode,
                String::equals,
                (Integer n) -> n.hashCode(),
                (str, num) -> str.equals(String.valueOf(num))
        );

        Assert.assertTrue(strategy.heterogeneousEquals("42", 42));

        strategy.switchSecondKeyHashingStrategy(
                num -> num * 2,
                (str, num) -> str.length() == num
        );

        Assert.assertFalse(strategy.heterogeneousEquals("42", 42));
        Assert.assertTrue(strategy.heterogeneousEquals("hi", 2));
    }

    @Test
    public void testDoubleStrategyHashMapPutAndGetWithFirstKey()
    {
        DoubleHashingStrategy<String, Integer> strategy = new DoubleHashingStrategy<>(
                String::hashCode,
                String::equals,
                (Integer n) -> n.hashCode(),
                (str, num) -> str.equals(String.valueOf(num))
        );
        DoubleStrategyHashMap<String, String, Integer> map = new DoubleStrategyHashMap<>(strategy);

        map.put("key1", "value1");
        map.put("key2", "value2");

        Assert.assertEquals("value1", map.getWithFirstKey("key1"));
        Assert.assertEquals("value2", map.getWithFirstKey("key2"));
        Assert.assertNull(map.getWithFirstKey("key3"));
    }

    @Test
    public void testDoubleStrategyHashMapRemove()
    {
        DoubleHashingStrategy<String, Integer> strategy = new DoubleHashingStrategy<>(
                String::hashCode,
                String::equals,
                (Integer n) -> n.hashCode(),
                (str, num) -> str.equals(String.valueOf(num))
        );
        DoubleStrategyHashMap<String, String, Integer> map = new DoubleStrategyHashMap<>(strategy);

        map.put("key1", "value1");
        Assert.assertEquals(1, map.size());
        map.remove("key1");
        Assert.assertEquals(0, map.size());
        Assert.assertNull(map.getWithFirstKey("key1"));
    }

    @Test
    public void testDoubleStrategyHashMapSize()
    {
        DoubleHashingStrategy<String, Integer> strategy = new DoubleHashingStrategy<>(
                String::hashCode,
                String::equals,
                (Integer n) -> n.hashCode(),
                (str, num) -> str.equals(String.valueOf(num))
        );
        DoubleStrategyHashMap<String, String, Integer> map = new DoubleStrategyHashMap<>(strategy);

        Assert.assertEquals(0, map.size());
        map.put("a", "1");
        Assert.assertEquals(1, map.size());
        map.put("b", "2");
        Assert.assertEquals(2, map.size());
    }

    @Test
    public void testDoubleStrategyHashMapOverwrite()
    {
        DoubleHashingStrategy<String, Integer> strategy = new DoubleHashingStrategy<>(
                String::hashCode,
                String::equals,
                (Integer n) -> n.hashCode(),
                (str, num) -> str.equals(String.valueOf(num))
        );
        DoubleStrategyHashMap<String, String, Integer> map = new DoubleStrategyHashMap<>(strategy);

        map.put("key", "original");
        Assert.assertEquals("original", map.getWithFirstKey("key"));
        map.put("key", "updated");
        Assert.assertEquals("updated", map.getWithFirstKey("key"));
        Assert.assertEquals(1, map.size());
    }
}
