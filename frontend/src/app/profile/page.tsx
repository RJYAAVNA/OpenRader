"use client";

import { FormEvent, useCallback, useEffect, useMemo, useRef, useState } from "react";
import { api, Source } from "@/lib/api";
import { RSS_CATALOG } from "@/data/rssCatalog";
import { SOURCE_GROUPS } from "@/data/categories";

type SourceForm = Omit<Source, "id">;
const emptySource: SourceForm = { name: "", url: "", category: "RSS", groupName: "未分类", enabled: true };

function toggleGroup(group: string, setOpenGroups: React.Dispatch<React.SetStateAction<string[]>>) {
  setOpenGroups((current) => current.includes(group)
    ? current.filter((item) => item !== group)
    : [...current, group]);
}

export default function Profile() {
  const [sources, setSources] = useState<Source[]>([]);
  const [form, setForm] = useState<SourceForm>(emptySource);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState("数据源自动参与后台抓取");
  const [selected, setSelected] = useState<string[]>([]);
  const [openCatalogGroups, setOpenCatalogGroups] = useState<string[]>([]);
  const [openSourceGroups, setOpenSourceGroups] = useState<string[]>([]);
  const catalogGroupsInitialized = useRef(false);
  const sourceGroupsInitialized = useRef(false);
  const enabledCount = useMemo(() => sources.filter((source) => source.enabled).length, [sources]);
  const existingUrls = useMemo(() => new Set(sources.map((source) => source.url)), [sources]);
  const catalogGroupByUrl = useMemo(() => new Map(RSS_CATALOG.map((item) => [item.url, item.group])), []);
  const effectiveGroup = useCallback((source: Source) => source.groupName === "未分类"
    ? (catalogGroupByUrl.get(source.url) ?? "未分类")
    : source.groupName, [catalogGroupByUrl]);
  const catalogGroups = useMemo(() => SOURCE_GROUPS
    .map((group) => ({ group, items: RSS_CATALOG.filter((item) => item.group === group) }))
    .filter(({ items }) => items.length > 0), []);
  const sourceGroups = useMemo(() => SOURCE_GROUPS
    .map((group) => ({
      group,
      items: sources
        .filter((source) => effectiveGroup(source) === group)
        .sort((a, b) => a.name.localeCompare(b.name, "zh-CN"))
    }))
    .filter(({ items }) => items.length > 0), [sources, effectiveGroup]);

  useEffect(() => {
    void loadSources();
  }, []);

  useEffect(() => {
    if (!catalogGroupsInitialized.current && catalogGroups[0]) {
      catalogGroupsInitialized.current = true;
      setOpenCatalogGroups([catalogGroups[0].group]);
    }
  }, [catalogGroups]);

  useEffect(() => {
    if (!sourceGroupsInitialized.current && sourceGroups[0]) {
      sourceGroupsInitialized.current = true;
      setOpenSourceGroups([sourceGroups[0].group]);
    }
  }, [sourceGroups]);

  async function loadSources() {
    setSources(await api.sources());
  }

  function goBack() {
    if (window.history.length > 1) {
      window.history.back();
    } else {
      window.location.assign("/");
    }
  }

  async function saveSource(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    try {
      if (editingId) {
        await api.updateSource(editingId, form);
        setStatus("数据源已更新");
      } else {
        await api.createSource(form);
        setStatus("数据源已添加");
      }
      setForm(emptySource);
      setEditingId(null);
      await loadSources();
    } catch (err) {
      setStatus(err instanceof Error ? err.message : "保存失败");
    } finally {
      setLoading(false);
    }
  }

  async function deleteSource(id: number) {
    setLoading(true);
    try {
      await api.deleteSource(id);
      await loadSources();
      setStatus("数据源已删除");
    } catch (err) {
      setStatus(err instanceof Error ? err.message : "删除失败");
    } finally {
      setLoading(false);
    }
  }

  function editSource(source: Source) {
    setEditingId(source.id);
    setForm({ name: source.name, url: source.url, category: source.category, groupName: effectiveGroup(source), enabled: source.enabled });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function addSelected() {
    const candidates = RSS_CATALOG.filter((item) => selected.includes(item.url) && !existingUrls.has(item.url));
    if (candidates.length === 0) {
      setStatus("请选择尚未添加的数据源");
      return;
    }
    setLoading(true);
    let added = 0;
    for (const item of candidates) {
      try {
        await api.createSource({ name: item.name, url: item.url, category: "RSS", groupName: item.group, enabled: true });
        added++;
      } catch {
        // Keep adding the remaining selected sources.
      }
    }
    await loadSources();
    setSelected([]);
    setStatus(`已添加 ${added} 个推荐数据源`);
    setLoading(false);
  }

  function toggleSelected(url: string) {
    setSelected((current) => current.includes(url) ? current.filter((item) => item !== url) : [...current, url]);
  }

  return (
    <main className="app-shell">
      <button className="profile-back" type="button" onClick={goBack} aria-label="返回上一页">
        <span aria-hidden="true">←</span>
        返回
      </button>
      <header className="app-header">
        <div>
          <span className="eyebrow">PROFILE / CONTROL CENTER</span>
          <h1>我的</h1>
          <p>维护你的雷达输入与个人偏好。</p>
        </div>
        <div className="source-stat"><strong>{enabledCount}</strong><span>在线源</span></div>
      </header>

      <section className="profile-card">
        <div className="section-heading">
          <div><span className="section-index">TOP RSS DIRECTORY</span><h2>推荐数据源</h2></div>
          <a className="source-credit" href="https://github.com/weekend-project-space/top-rss-list" target="_blank" rel="noreferrer">来源</a>
        </div>
        <p className="section-note">勾选感兴趣的来源后统一添加，已订阅的数据源不可重复选择。</p>
        <div className="group-accordion">
          {catalogGroups.map(({ group, items }) => {
            const isOpen = openCatalogGroups.includes(group);
            return (
              <section className={`group-section ${isOpen ? "is-open" : ""}`} key={group}>
                <button className="group-toggle" type="button" aria-expanded={isOpen} onClick={() => toggleGroup(group, setOpenCatalogGroups)}>
                  <span>{group}<small>{items.length} 个来源</small></span>
                  <span className="group-chevron" aria-hidden="true">⌄</span>
                </button>
                {isOpen ? (
                  <div className="catalog-list">
                    {items.map((item) => {
                      const exists = existingUrls.has(item.url);
                      return (
                        <label className={`catalog-row ${exists ? "is-added" : ""}`} key={item.url}>
                          <input type="checkbox" checked={exists || selected.includes(item.url)} disabled={exists || loading} onChange={() => toggleSelected(item.url)} />
                          <span><strong>{item.name}</strong><small>{item.group}</small></span>
                          <em>{exists ? "已添加" : "可订阅"}</em>
                        </label>
                      );
                    })}
                  </div>
                ) : null}
              </section>
            );
          })}
        </div>
        <button className="catalog-confirm" type="button" disabled={loading || selected.length === 0} onClick={addSelected}>确认添加 {selected.length > 0 ? selected.length : ""}</button>
      </section>

      <section className="profile-card">
        <div className="section-heading">
          <div><span className="section-index">SOURCE CONFIG</span><h2>{editingId ? "编辑数据源" : "添加数据源"}</h2></div>
        </div>
        <form className="source-form" onSubmit={saveSource}>
          <label>名称<input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required /></label>
          <label>RSS / Feed 地址<input type="url" value={form.url} onChange={(event) => setForm({ ...form, url: event.target.value })} required /></label>
          <div className="form-grid">
            <label>类型<select value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}><option value="RSS">RSS</option><option value="Feed">网站 Feed</option><option value="Newsletter">Newsletter</option></select></label>
            <label>状态<select value={form.enabled ? "true" : "false"} onChange={(event) => setForm({ ...form, enabled: event.target.value === "true" })}><option value="true">启用</option><option value="false">停用</option></select></label>
          </div>
          <label>来源类别<select value={form.groupName} onChange={(event) => setForm({ ...form, groupName: event.target.value })}>{SOURCE_GROUPS.map((item) => <option value={item} key={item}>{item}</option>)}</select></label>
          <button type="submit" disabled={loading}>{editingId ? "保存修改" : "添加到雷达"}</button>
          {editingId ? <button type="button" className="secondary-button" onClick={() => { setEditingId(null); setForm(emptySource); }}>取消编辑</button> : null}
        </form>
        <div className="form-status">{status}</div>
      </section>

      <section className="profile-card">
        <div className="section-heading">
          <div><span className="section-index">ACTIVE SOURCES</span><h2>数据源管理</h2></div>
          <span className="counter">{sources.length} 个</span>
        </div>
        <div className="group-accordion">
          {sourceGroups.map(({ group, items }) => {
            const isOpen = openSourceGroups.includes(group);
            return (
              <section className={`group-section ${isOpen ? "is-open" : ""}`} key={group}>
                <button className="group-toggle" type="button" aria-expanded={isOpen} onClick={() => toggleGroup(group, setOpenSourceGroups)}>
                  <span>{group}<small>{items.length} 个来源</small></span>
                  <span className="group-chevron" aria-hidden="true">⌄</span>
                </button>
                {isOpen ? (
                  <div className="source-list">
                    {items.map((source) => (
                      <article className="source-row" key={source.id}>
                        <div className="source-state"><span className={`status-dot ${source.enabled ? "" : "offline"}`} /></div>
                        <div>
                          <strong>{source.name}</strong>
                          <span>{source.url}</span>
                          <small>{effectiveGroup(source)} · {source.category} · {source.enabled ? "运行中" : "已停用"}</small>
                        </div>
                        <div className="row-actions">
                          <button type="button" className="mini-button" onClick={() => editSource(source)}>编辑</button>
                          <button type="button" className="mini-button danger" onClick={() => deleteSource(source.id)}>删除</button>
                        </div>
                      </article>
                    ))}
                  </div>
                ) : null}
              </section>
            );
          })}
        </div>
      </section>
    </main>
  );
}
