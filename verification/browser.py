"""Exercise the shipped static companion in isolated desktop and mobile profiles."""
from pathlib import Path
from tempfile import TemporaryDirectory
from playwright.sync_api import sync_playwright

url = Path("index.html").resolve().as_uri()
with sync_playwright() as p, TemporaryDirectory() as temp:
    browser = p.chromium.launch(channel="chrome", args=["--no-sandbox"])
    for width in (1280, 390):
        page = browser.new_page(viewport={"width":width,"height":850})
        errors = []
        page.on("pageerror",lambda error: errors.append(str(error)))
        page.on("dialog",lambda d:d.accept())
        page.goto(url)
        def tab(name): page.locator('[data-tab="'+name+'"]').click()
        def total(): return page.locator('#spent').inner_text()
        assert total() == '₹1,200.00'
        tab('members')
        page.locator('#memberName').fill('Meera')
        page.locator('#memberForm button').click()
        page.reload()
        assert page.locator('#count').inner_text() == '5'
        page.locator('#quickExpense').click()
        for method in ('equal','exact','percent'):
            page.locator('#description').fill('Cab '+method)
            page.locator('#amount').fill('100')
            page.locator('#split').select_option(method)
            for field in page.locator('[data-share]').all(): field.fill('20')
            if method=='percent':
                page.locator('[data-share]').first.fill('10')
                page.locator('#expenseForm button').click()
                assert '100%' in page.locator('#message').inner_text()
                page.locator('[data-share]').first.fill('20')
            page.locator('#expenseForm button').click()
        assert total()=='₹1,500.00'
        page.locator('[data-delete]').first.click()
        assert total()=='₹1,400.00'
        tab('settle')
        before=page.locator('#outstanding').inner_text()
        page.locator('[data-pay]').first.click()
        assert total()=='₹1,400.00' and page.locator('#outstanding').inner_text()!=before
        for button,suffix in [('csvBtn','.csv'),('exportBtn','.txt')]:
            with page.expect_download() as download: page.locator('#'+button).click()
            assert download.value.suggested_filename.endswith(suffix)
            assert Path(download.value.path()).stat().st_size>30
        tab('insights')
        page.locator('#activitySearch').fill('Cab exact')
        assert page.locator('#activityLedger .timeline-entry').count()==1
        with page.expect_download() as download: page.locator('#backupBtn').click()
        backup=Path(temp)/'backup.json'
        download.value.save_as(backup)
        tab('settle')
        page.locator('#resetBtn').click()
        assert total()=='₹1,200.00'
        tab('insights')
        page.locator('#restoreInput').set_input_files(backup)
        page.wait_for_function("document.querySelector('#spent').textContent==='₹1,400.00'")
        page.locator('#restoreInput').set_input_files({'name':'broken.json','mimeType':'application/json','buffer':b'{}'})
        page.wait_for_function("document.querySelector('#message .error')!==null")
        assert total()=='₹1,400.00'
        for view in ('dashboard','expenses','settle','members','insights'):
            tab(view)
            assert page.evaluate('document.documentElement.scrollWidth <= innerWidth'), view
        assert not errors, errors
        print('PASS',width,'px: navigation, splits, validation, deletion, repayment, persistence, exports, restore, reset and layout')
        page.close()
    browser.close()
