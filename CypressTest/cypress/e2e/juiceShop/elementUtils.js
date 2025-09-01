export class ElementUtils {
    /**
     * Kliknięcie elementu po przewinięciu do widoku, retry do 15 sekund jeśli przykryty
     * @param {string} selector - CSS lub XPath
     */
    static clickWhenUncovered(selector) {
        const timeout = 15000;
        const isXPath = selector.startsWith('//') || selector.startsWith('(.//)');
        const getEl = isXPath ? cy.xpath(selector, { timeout }) : cy.get(selector, { timeout });

        getEl.scrollIntoView().should($el => {
            const rect = $el[0].getBoundingClientRect();
            const elAtPoint = document.elementFromPoint(rect.left + rect.width / 2, rect.top + rect.height / 2);
            if (elAtPoint !== $el[0]) {
                throw new Error('Element is still covered');
            }
        }, { timeout }).click();
    }
}