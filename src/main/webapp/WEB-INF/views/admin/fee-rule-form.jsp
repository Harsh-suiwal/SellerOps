<c:set var="editing" value="${form.id != null}"/>
<t:page title="${editing ? 'Edit fee rule' : 'New fee rule'}" nav="/admin/fee-rules" backUrl="/admin/fee-rules" backLabel="Fee rules">
  <jsp:attribute name="actions"><c:if test="${editing}"><t:action url="/admin/fee-rules/${form.id}/delete" label="Delete rule" style="danger" confirm="Orders on these days will have no fee rule. Lines that are already imported don't change."/></c:if></jsp:attribute>
  <jsp:body><form:form modelAttribute="form" cssClass="form form-narrow">
    <t:ruleError/>
    <section class="card"><div class="card-body form">
      <t:select path="channel" label="Channel" placeholder="Choose a channel"><c:forEach items="${channels}" var="c1"><t:option value="${c1}" label="${f:label(c1)}"/></c:forEach></t:select>
      <div class="form-grid">
        <t:input path="commissionPercent" label="Commission (%)" type="number" step="0.01" min="0"/>
        <t:input path="fixedFee" label="Fixed fee per order (₹)" type="number" step="0.01" min="0"/>
        <t:input path="validFrom" label="First day" type="date"/>
        <t:input path="validTo" label="Last day" type="date" optional="true" hint="Leave empty for no end date"/>
      </div>
    </div></section>
    <div class="form-foot"><button class="button primary">Save fee rule</button><a class="button" href="<c:url value='/admin/fee-rules'/>">Cancel</a></div>
  </form:form></jsp:body>
</t:page>
