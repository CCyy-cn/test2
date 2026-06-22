from __future__ import annotations

import json
import sys
import time
from dataclasses import dataclass, field
from typing import Callable

from selenium import webdriver
from selenium.common.exceptions import TimeoutException
from selenium.webdriver import Chrome
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.select import Select
from selenium.webdriver.support.ui import WebDriverWait


BASE_URL = "http://127.0.0.1:3302"
WAIT_SECONDS = 20


@dataclass
class StepResult:
    page: str
    actions: list[str] = field(default_factory=list)
    ok: bool = True
    error: str = ""


def make_driver() -> Chrome:
    options = Options()
    options.add_argument("--headless=new")
    options.add_argument("--disable-gpu")
    options.add_argument("--no-sandbox")
    options.add_argument("--window-size=1600,1400")
    options.set_capability("goog:loggingPrefs", {"browser": "ALL"})
    return webdriver.Chrome(options=options)


def wait(driver: Chrome) -> WebDriverWait:
    return WebDriverWait(driver, WAIT_SECONDS)


def click_text(driver: Chrome, text: str, exact: bool = True, index: int = 0):
    xpath = f"//button[normalize-space()='{text}']" if exact else f"//button[contains(., '{text}')]"
    buttons = wait(driver).until(lambda d: [b for b in d.find_elements(By.XPATH, xpath) if b.is_displayed()])
    buttons[index].click()


def visible_dialog(driver: Chrome):
    dialogs = driver.find_elements(By.CSS_SELECTOR, ".el-dialog")
    for dialog in dialogs[::-1]:
        if dialog.is_displayed():
            return dialog
    raise RuntimeError("未找到可见弹窗")


def dialog_title(driver: Chrome) -> str:
    return visible_dialog(driver).find_element(By.CSS_SELECTOR, ".el-dialog__title").text


def dialog_input(driver: Chrome, placeholder: str):
    dialog = visible_dialog(driver)
    return dialog.find_element(By.XPATH, f".//input[@placeholder='{placeholder}']")


def dialog_textarea(driver: Chrome, placeholder: str):
    dialog = visible_dialog(driver)
    return dialog.find_element(By.XPATH, f".//textarea[@placeholder='{placeholder}']")


def dialog_buttons(driver: Chrome, text: str):
    dialog = visible_dialog(driver)
    return [b for b in dialog.find_elements(By.XPATH, f".//button[normalize-space()='{text}']") if b.is_displayed()]


def close_dialog(driver: Chrome):
    buttons = dialog_buttons(driver, "取消")
    if buttons:
        buttons[-1].click()
    else:
        visible_dialog(driver).find_element(By.CSS_SELECTOR, ".el-dialog__headerbtn").click()
    wait(driver).until(lambda d: not any(el.is_displayed() for el in d.find_elements(By.CSS_SELECTOR, ".el-dialog")))


def confirm_dialog(driver: Chrome):
    dialog_buttons(driver, "确定")[-1].click()


def wait_toast(driver: Chrome) -> str:
    try:
        toast = wait(driver).until(lambda d: next((el for el in d.find_elements(By.CSS_SELECTOR, ".el-message") if el.is_displayed()), None))
        text = toast.text.strip()
        time.sleep(0.4)
        return text
    except TimeoutException:
        return ""


def fill_input(el, value: str):
    el.send_keys(Keys.CONTROL, "a")
    el.send_keys(value)


def go(driver: Chrome, route: str):
    driver.get(f"{BASE_URL}/#{route}")
    wait(driver).until(lambda d: route in d.current_url)
    time.sleep(0.8)


def first_row_action(driver: Chrome, text: str):
    xpath = f"(//div[contains(@class,'el-table__body-wrapper')]//button[normalize-space()='{text}'])[1]"
    wait(driver).until(EC.element_to_be_clickable((By.XPATH, xpath))).click()
    time.sleep(0.4)


def find_first_row_text(driver: Chrome, cell_index: int) -> str:
    row = wait(driver).until(EC.presence_of_element_located((By.XPATH, "(//div[contains(@class,'el-table__body-wrapper')]//tbody/tr)[1]")))
    return row.find_elements(By.TAG_NAME, "td")[cell_index].text.strip()


def filter_query_reset(driver: Chrome, input_placeholder: str | None = None, value: str | None = None):
    if input_placeholder and value is not None:
        field = wait(driver).until(EC.presence_of_element_located((By.XPATH, f"//input[@placeholder='{input_placeholder}']")))
        fill_input(field, value)
    click_text(driver, "查询")
    time.sleep(0.5)
    click_text(driver, "重置")
    time.sleep(0.5)


def login(driver: Chrome, role_id: str, phone: str, password: str, target: str):
    driver.get(f"{BASE_URL}/#/login")
    wait(driver).until(EC.presence_of_element_located((By.CSS_SELECTOR, "select.role-select")))
    Select(driver.find_element(By.CSS_SELECTOR, "select.role-select")).select_by_value(role_id)
    inputs = [el for el in driver.find_elements(By.CSS_SELECTOR, "input") if el.is_displayed()]
    fill_input(inputs[0], phone)
    fill_input(inputs[1], password)
    click_text(driver, "登录系统")
    wait(driver).until(lambda d: target in d.current_url)
    time.sleep(1)


def pick_select_option(driver: Chrome, label: str, index: int = 0):
    dialog = visible_dialog(driver)
    wrappers = [el for el in dialog.find_elements(By.XPATH, ".//label[normalize-space()='{0}']/ancestor::div[contains(@class,'el-form-item')]//div[contains(@class,'el-select')]".format(label)) if el.is_displayed()]
    wrappers[index].click()
    time.sleep(0.4)
    option = wait(driver).until(EC.element_to_be_clickable((By.XPATH, "(//div[contains(@class,'el-select-dropdown') and not(contains(@style,'display: none'))]//li[not(contains(@class,'is-disabled'))])[1]")))
    option.click()
    time.sleep(0.3)


def pick_select_by_text(driver: Chrome, label: str, option_text: str):
    dialog = visible_dialog(driver)
    wrapper = [el for el in dialog.find_elements(By.XPATH, ".//label[normalize-space()='{0}']/ancestor::div[contains(@class,'el-form-item')]//div[contains(@class,'el-select')]".format(label)) if el.is_displayed()][0]
    wrapper.click()
    time.sleep(0.4)
    option = wait(driver).until(EC.element_to_be_clickable((By.XPATH, f"//div[contains(@class,'el-select-dropdown') and not(contains(@style,'display: none'))]//li[.//span[normalize-space()='{option_text}']]")))
    option.click()
    time.sleep(0.3)


def pick_date(driver: Chrome, label: str, value: str):
    dialog = visible_dialog(driver)
    field = dialog.find_element(By.XPATH, ".//label[normalize-space()='{0}']/ancestor::div[contains(@class,'el-form-item')]//input".format(label))
    fill_input(field, value)
    field.send_keys(Keys.ENTER)
    time.sleep(0.3)


def browser_errors(driver: Chrome) -> list[str]:
    logs = []
    for item in driver.get_log("browser"):
        level = item.get("level", "")
        if level in {"SEVERE", "WARNING"}:
            logs.append(item.get("message", ""))
    return logs


def run_admin(driver: Chrome) -> list[StepResult]:
    results: list[StepResult] = []

    def record(page: str, fn: Callable[[StepResult], None]):
        step = StepResult(page=page)
        try:
            fn(step)
            errs = browser_errors(driver)
            if errs:
                step.actions.append("browser-log:" + " | ".join(errs[:3]))
        except Exception as exc:  # noqa: BLE001
            step.ok = False
            step.error = str(exc)
        results.append(step)

    login(driver, "1", "13077027569", "123456", "/sys/usermanage")

    def carousel(step: StepResult):
        go(driver, "/carousel/index")
        filter_query_reset(driver, "请输入轮播图标题", "轮播")
        first_row_action(driver, "查看")
        step.actions.append("查看")
        close_dialog(driver)
        original = find_first_row_text(driver, 1)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入轮播图标题"), original + "回归测")
        confirm_dialog(driver)
        step.actions.append("编辑提交:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入轮播图标题"), original)
        confirm_dialog(driver)
        step.actions.append("编辑回滚:" + wait_toast(driver))

    def news(step: StepResult):
        go(driver, "/news/index")
        filter_query_reset(driver, "请输入资讯标题", "资讯")
        first_row_action(driver, "查看")
        step.actions.append("查看")
        close_dialog(driver)
        original = find_first_row_text(driver, 0)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入资讯标题"), original + "回归测")
        confirm_dialog(driver)
        step.actions.append("编辑提交:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入资讯标题"), original)
        confirm_dialog(driver)
        step.actions.append("编辑回滚:" + wait_toast(driver))

    def notice(step: StepResult):
        go(driver, "/notice/index")
        filter_query_reset(driver, "请输入公告标题", "公告")
        first_row_action(driver, "查看")
        step.actions.append("查看")
        close_dialog(driver)
        original = find_first_row_text(driver, 0)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入公告标题"), original + "回归测")
        confirm_dialog(driver)
        step.actions.append("编辑提交:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入公告标题"), original)
        confirm_dialog(driver)
        step.actions.append("编辑回滚:" + wait_toast(driver))

    def category_admin(step: StepResult):
        go(driver, "/greenerycategory/indexjumoz")
        filter_query_reset(driver, "请输入分类名称", "回归分类")
        click_text(driver, "新增分类")
        name = f"回归分类{int(time.time())}"
        fill_input(dialog_input(driver, "请输入分类名称"), name)
        fill_input(dialog_textarea(driver, "请输入分类备注"), "后台回归测试分类")
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        field = wait(driver).until(EC.presence_of_element_located((By.XPATH, "//input[@placeholder='请输入分类名称']")))
        fill_input(field, name)
        click_text(driver, "查询")
        time.sleep(0.5)
        first_row_action(driver, "编辑")
        fill_input(dialog_textarea(driver, "请输入分类备注"), "后台回归测试分类-已编辑")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def area_admin(step: StepResult):
        go(driver, "/greeneryarea/indexevxxg")
        filter_query_reset(driver, "请输入区域名称", "回归区域")
        click_text(driver, "新增绿化区域")
        name = f"回归区域{int(time.time())}"
        fill_input(dialog_input(driver, "请输入区域名称"), name)
        fill_input(dialog_input(driver, "请输入地理位置"), "南通大学测试区域")
        fill_input(dialog_textarea(driver, "请输入区域描述"), "后台回归测试区域")
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        field = wait(driver).until(EC.presence_of_element_located((By.XPATH, "//input[@placeholder='请输入区域名称']")))
        fill_input(field, name)
        click_text(driver, "查询")
        time.sleep(0.5)
        first_row_action(driver, "编辑")
        fill_input(dialog_textarea(driver, "请输入区域描述"), "后台回归测试区域-已编辑")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def greenery_admin(step: StepResult):
        go(driver, "/greenery/indexgpraf")
        click_text(driver, "查询")
        click_text(driver, "重置")
        original = find_first_row_text(driver, 0)
        first_row_action(driver, "查看")
        step.actions.append("查看")
        close_dialog(driver)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入植物名称"), original + "回归测")
        confirm_dialog(driver)
        step.actions.append("编辑提交:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入植物名称"), original)
        confirm_dialog(driver)
        step.actions.append("编辑回滚:" + wait_toast(driver))

    def mapannotation_admin(step: StepResult):
        go(driver, "/mapannotation/indexclqsn")
        click_text(driver, "查询")
        click_text(driver, "重置")
        click_text(driver, "新增标注")
        label = f"回归标注{int(time.time())}"
        pick_select_option(driver, "关联绿化")
        fill_input(dialog_input(driver, "请输入纬度"), "31.98010")
        fill_input(dialog_input(driver, "请输入经度"), "120.89420")
        fill_input(dialog_input(driver, "请输入标注标签"), label)
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入标注标签"), label + "-改")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def greenerycomment_admin(step: StepResult):
        go(driver, "/greenerycomment/indexsejwy")
        click_text(driver, "查询")
        click_text(driver, "重置")
        first_row_action(driver, "通过")
        click_text(driver, "确定")
        step.actions.append("通过:" + wait_toast(driver))
        first_row_action(driver, "拒绝")
        click_text(driver, "确定")
        step.actions.append("拒绝:" + wait_toast(driver))

    def greenerycollect_admin(step: StepResult):
        go(driver, "/greenerycollect/index")
        click_text(driver, "查询")
        click_text(driver, "重置")
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def browsehistory_admin(step: StepResult):
        go(driver, "/browsehistory/index")
        click_text(driver, "查询")
        click_text(driver, "重置")
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def maintenanceplan_create(step: StepResult):
        go(driver, "/maintenanceplan/create")
        inputs = driver.find_elements(By.XPATH, "//input[@placeholder='请输入计划标题']")
        fill_input(inputs[0], f"后台计划{int(time.time())}")
        driver.find_element(By.XPATH, "//label[normalize-space()='绿化选择']/ancestor::div[contains(@class,'el-form-item')]//div[contains(@class,'el-select')]").click()
        wait(driver).until(EC.element_to_be_clickable((By.XPATH, "(//div[contains(@class,'el-select-dropdown') and not(contains(@style,'display: none'))]//li[1])[1]"))).click()
        driver.find_element(By.XPATH, "//label[normalize-space()='负责管理员']/ancestor::div[contains(@class,'el-form-item')]//div[contains(@class,'el-select')]").click()
        wait(driver).until(EC.element_to_be_clickable((By.XPATH, "(//div[contains(@class,'el-select-dropdown') and not(contains(@style,'display: none'))]//li[1])[1]"))).click()
        for label, value in [("开始日期", "2026-04-20"), ("结束日期", "2026-04-25")]:
            field = driver.find_element(By.XPATH, f"//label[normalize-space()='{label}']/ancestor::div[contains(@class,'el-form-item')]//input")
            fill_input(field, value)
            field.send_keys(Keys.ENTER)
        textarea = driver.find_element(By.XPATH, "//textarea[@placeholder='请输入维护内容']")
        fill_input(textarea, "后台回归测试维护计划")
        click_text(driver, "提交")
        step.actions.append("提交:" + wait_toast(driver))

    def post_admin(step: StepResult):
        go(driver, "/post/index")
        filter_query_reset(driver, "请输入帖子标题", "帖子")
        original = find_first_row_text(driver, 0)
        first_row_action(driver, "查看")
        step.actions.append("查看")
        close_dialog(driver)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入帖子标题"), original + "回归测")
        confirm_dialog(driver)
        step.actions.append("编辑提交:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入帖子标题"), original)
        confirm_dialog(driver)
        step.actions.append("编辑回滚:" + wait_toast(driver))

    for name, fn in [
        ("/carousel/index", carousel),
        ("/news/index", news),
        ("/notice/index", notice),
        ("/greenerycategory/indexjumoz", category_admin),
        ("/greeneryarea/indexevxxg", area_admin),
        ("/greenery/indexgpraf", greenery_admin),
        ("/mapannotation/indexclqsn", mapannotation_admin),
        ("/greenerycomment/indexsejwy", greenerycomment_admin),
        ("/greenerycollect/index", greenerycollect_admin),
        ("/browsehistory/index", browsehistory_admin),
        ("/maintenanceplan/create", maintenanceplan_create),
        ("/post/index", post_admin),
    ]:
        record(name, fn)

    return results


def run_greenery_manager(driver: Chrome) -> list[StepResult]:
    results: list[StepResult] = []

    def record(page: str, fn: Callable[[StepResult], None]):
        step = StepResult(page=page)
        try:
            fn(step)
            errs = browser_errors(driver)
            if errs:
                step.actions.append("browser-log:" + " | ".join(errs[:3]))
        except Exception as exc:  # noqa: BLE001
            step.ok = False
            step.error = str(exc)
        results.append(step)

    login(driver, "4", "13554923145", "123456", "/greenerymanager/edit")

    def category(step: StepResult):
        go(driver, "/greenerycategory/index")
        filter_query_reset(driver, "请输入分类名称", "管端分类")
        click_text(driver, "新增分类")
        name = f"管端分类{int(time.time())}"
        fill_input(dialog_input(driver, "请输入分类名称"), name)
        fill_input(dialog_textarea(driver, "请输入分类备注"), "绿化管理员回归分类")
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        field = wait(driver).until(EC.presence_of_element_located((By.XPATH, "//input[@placeholder='请输入分类名称']")))
        fill_input(field, name)
        click_text(driver, "查询")
        time.sleep(0.5)
        first_row_action(driver, "编辑")
        fill_input(dialog_textarea(driver, "请输入分类备注"), "绿化管理员回归分类-已编辑")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def area(step: StepResult):
        go(driver, "/greeneryarea/index")
        filter_query_reset(driver, "请输入区域名称", "管端区域")
        click_text(driver, "新增区域")
        name = f"管端区域{int(time.time())}"
        fill_input(dialog_input(driver, "请输入区域名称"), name)
        fill_input(dialog_input(driver, "请输入地理位置"), "绿化管理员测试位置")
        fill_input(dialog_textarea(driver, "请输入区域描述"), "绿化管理员回归区域")
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        field = wait(driver).until(EC.presence_of_element_located((By.XPATH, "//input[@placeholder='请输入区域名称']")))
        fill_input(field, name)
        click_text(driver, "查询")
        time.sleep(0.5)
        first_row_action(driver, "编辑")
        fill_input(dialog_textarea(driver, "请输入区域描述"), "绿化管理员回归区域-已编辑")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def greenery(step: StepResult):
        go(driver, "/greenery/index")
        click_text(driver, "查询")
        click_text(driver, "重置")
        original = find_first_row_text(driver, 0)
        first_row_action(driver, "查看")
        step.actions.append("查看")
        close_dialog(driver)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入植物名称"), original + "回归测")
        confirm_dialog(driver)
        step.actions.append("编辑提交:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入植物名称"), original)
        confirm_dialog(driver)
        step.actions.append("编辑回滚:" + wait_toast(driver))

    def greenerycomment(step: StepResult):
        go(driver, "/greenerycomment/index")
        click_text(driver, "查询")
        click_text(driver, "重置")
        first_row_action(driver, "审核")
        step.actions.append("打开审核")
        pick_select_by_text(driver, "审核状态", "已通过")
        confirm_dialog(driver)
        step.actions.append("审核提交:" + wait_toast(driver))

    def maintenanceplan(step: StepResult):
        go(driver, "/maintenanceplan/index")
        click_text(driver, "查询")
        click_text(driver, "重置")
        click_text(driver, "新增维护计划")
        name = f"管端计划{int(time.time())}"
        fill_input(dialog_input(driver, "请输入计划标题"), name)
        pick_select_option(driver, "绿化选择")
        pick_date(driver, "开始日期", "2026-04-20")
        pick_date(driver, "结束日期", "2026-04-26")
        fill_input(dialog_textarea(driver, "请输入维护内容"), "绿化管理员回归维护计划")
        pick_select_by_text(driver, "状态", "待执行")
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        field = wait(driver).until(EC.presence_of_element_located((By.XPATH, "//input[@placeholder='请输入计划标题']")))
        fill_input(field, name)
        click_text(driver, "查询")
        time.sleep(0.5)
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入计划标题"), name + "-改")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    def mapannotation(step: StepResult):
        go(driver, "/mapannotation/index")
        click_text(driver, "查询")
        click_text(driver, "重置")
        click_text(driver, "新增标注点")
        label = f"管端标注{int(time.time())}"
        pick_select_option(driver, "关联绿化")
        fill_input(dialog_input(driver, "请输入纬度"), "31.98080")
        fill_input(dialog_input(driver, "请输入经度"), "120.89480")
        fill_input(dialog_input(driver, "请输入标注标签"), label)
        confirm_dialog(driver)
        step.actions.append("新增:" + wait_toast(driver))
        first_row_action(driver, "编辑")
        fill_input(dialog_input(driver, "请输入标注标签"), label + "-改")
        confirm_dialog(driver)
        step.actions.append("编辑:" + wait_toast(driver))
        first_row_action(driver, "删除")
        click_text(driver, "确定")
        step.actions.append("删除:" + wait_toast(driver))

    for name, fn in [
        ("/greenerycategory/index", category),
        ("/greeneryarea/index", area),
        ("/greenery/index", greenery),
        ("/greenerycomment/index", greenerycomment),
        ("/maintenanceplan/index", maintenanceplan),
        ("/mapannotation/index", mapannotation),
    ]:
        record(name, fn)

    return results


def main():
    role = sys.argv[1]
    driver = make_driver()
    try:
        if role == "admin":
            results = run_admin(driver)
        elif role == "manager":
            results = run_greenery_manager(driver)
        else:
            raise SystemExit("role must be admin or manager")
        print(json.dumps([step.__dict__ for step in results], ensure_ascii=False, indent=2))
    finally:
        driver.quit()


if __name__ == "__main__":
    main()
