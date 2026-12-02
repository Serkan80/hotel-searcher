---
applyTo: "quarkus/src/main/resources/META-INF/resources/js/**/*.js"
---

# Best practices for Alpine.js:

## // BAD — making a large dataset fully reactive
```javascript
// BAD — making a large dataset fully reactive
x-data="{
    allProducts: [...thousands of items...],  // All proxied!
    search: ''
}"
    
```

## // GOOD — store data outside, only reactive state is small
```javascript
<div
    x-data="productList()"
    x-init="products = await fetchProducts()"
>
document.addEventListener("alpine:init", () => {
    Alpine.data("productList", () => {
        let allProducts = [];  // NOT reactive
        return {
            search: '',
            products: [],  // Only the display slice is reactive
            page: 1,
            async init() {
                allProducts = await fetch('/api/products').then(r => r.json());
                this.products = allProducts.slice(0, 20);
            },
            get filtered() {
                return allProducts
                    .filter(p => p.name.toLowerCase().includes(this.search))
                    .slice(0, 20);
            }
        };
    });
});
```

## Use event delegation instead of x-on on every list item

```javascript
// BAD — 1000 event listeners for 1000 items
<template x-for="item in items" :key="item.id">
    <li @click="select(item)">{{ item.name }}</li>
</template>
```

## BETTER — one listener on the container

```javascript
<ul @click="handleItemClick($event)">
    <template x-for="item in items" :key="item.id">
        <li :data-id="item.id" x-text="item.name"></li>
    </template>
</ul>
```

## Split large x-data into smaller components
One giant x-data with 20 properties is harder to maintain and re-evaluates more than necessary.

## Debounce expensive computed getters

```javascript
<input x-model.debounce.300ms="search" />
// Rather than x-model.live which triggers on every keystroke
```
