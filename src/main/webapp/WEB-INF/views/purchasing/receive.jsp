<t:page title="Receive ${order.poNo()}" nav="/purchase-orders" backUrl="/purchase-orders/${order.id()}" backLabel="${order.poNo()}" text="Fill in what arrived. Leave a row empty if that product didn't come. Use a second batch row when one product has two expiry dates.">
  <form:form modelAttribute="form" cssClass="form">
    <t:ruleError/>
    <section class="card">
      <div class="card-head"><div><h2>Delivery to <c:out value="${order.warehouse()}"/></h2><p>From <c:out value="${order.supplier()}"/></p></div></div>
      <div class="card-body stack">
        <form:errors path="lines" cssClass="field-error"/>
        <div class="rows" data-rows>
          <c:forEach items="${form.lines}" var="row" varStatus="s"><c:set var="i" value="${s.index}"/>
            <div class="row receive-row" data-row>
              <div class="field span">
                <form:hidden path="lines[${i}].lineId" data-line-id="true"/>
                <c:forEach items="${order.lines()}" var="line"><c:if test="${line.id() == row.lineId}">
                  <span class="label" data-line-name><c:out value="${line.name()}"/></span>
                  <span class="hint">${line.remaining()} of ${line.ordered()} still to come</span>
                </c:if></c:forEach>
                <span><button class="button small-button" type="button" data-split-row><t:icon name="plus"/>Another batch</button></span>
              </div>
              <t:input path="lines[${i}].batchNo" label="Batch number" css="span"/>
              <t:input path="lines[${i}].expiryDate" label="Expiry date" type="date"/>
              <t:input path="lines[${i}].quantity" label="Units" type="number" min="1" mark="quantity"/>
              <button class="icon-button" type="button" data-remove-row><t:icon name="trash"/><span class="sr-only">Clear this row</span></button>
            </div>
          </c:forEach>
        </div>
      </div>
    </section>
    <div class="form-foot"><button class="button primary"><t:icon name="check"/>Add to stock</button><a class="button" href="<c:url value='/purchase-orders/${order.id()}'/>">Cancel</a></div>
    <template>
      <div class="row receive-row" data-row>
        <div class="field span"><input type="hidden" name="lines[__i__].lineId" data-line-id><span class="label" data-line-name></span><span class="hint">Another batch</span></div>
        <div class="field span"><label for="b__i__">Batch number</label><input class="input" id="b__i__" name="lines[__i__].batchNo" autocomplete="off"></div>
        <div class="field"><label for="e__i__">Expiry date</label><input class="input" id="e__i__" name="lines[__i__].expiryDate" type="date"></div>
        <div class="field"><label for="q__i__">Units</label><input class="input" id="q__i__" name="lines[__i__].quantity" type="number" min="1" data-quantity></div>
        <button class="icon-button" type="button" data-remove-row><t:icon name="trash"/><span class="sr-only">Clear this row</span></button>
      </div>
    </template>
  </form:form>
</t:page>
