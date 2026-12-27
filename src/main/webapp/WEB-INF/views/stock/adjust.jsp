<t:page title="Correct stock" nav="/stock" backUrl="/products/${batch.productId()}" backLabel="${batch.productName()}">
  <div class="split">
    <form:form modelAttribute="form" cssClass="form" action="${pageContext.request.contextPath}/stock/adjust">
      <form:hidden path="batchId"/>
      <t:ruleError/>
      <section class="card"><div class="card-body form">
        <t:select path="type" label="What happened?"><t:option value="ADJUSTMENT" label="The count was wrong (adjustment)"/><t:option value="WRITE_OFF" label="Units are expired or damaged (write-off)"/></t:select>
        <t:input path="quantity" label="Units" type="number" hint="Adjustment: use minus to remove units, such as -3. Write-off: enter the units to remove, such as 3."/>
        <t:input path="reason" label="Reason" type="textarea" hint="This is saved in the audit log."/>
      </div></section>
      <div class="form-foot"><button class="button primary">Save change</button><a class="button" href="<c:url value='/stock'/>">Cancel</a></div>
    </form:form>
    <section class="card"><div class="card-body"><dl class="facts">
      <div><dt>Product</dt><dd><c:out value="${batch.productName()}"/></dd></div>
      <div><dt>Batch</dt><dd class="batch-no"><c:out value="${batch.batchNo()}"/></dd></div>
      <div><dt>Warehouse</dt><dd><c:out value="${batch.warehouse()}"/></dd></div>
      <div><dt>Expiry</dt><dd><t:fresh batch="${batch}"/></dd></div>
      <div><dt>On hand</dt><dd>${batch.onHand()} units, ${batch.reserved()} reserved</dd></div>
      <div><dt>Can be removed</dt><dd>${batch.available()} units</dd></div>
    </dl></div></section>
  </div>
</t:page>
