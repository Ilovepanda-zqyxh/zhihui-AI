import { createApp } from "vue";
import App from "./App.vue";
import ArcoVue from "@arco-design/web-vue";
import ArcoVueIcon from "@arco-design/web-vue/es/icon";
import { createPinia } from "pinia";
import "@arco-design/web-vue/dist/arco.css";
import "@/styles/global.css";
import router from "./router";
import "@/access";
import { useThemeStore } from "@/store/themeStore";

const debounce = (fn: Function, delay: number) => {
    let timer: ReturnType<typeof setTimeout>;
    return function (this: any, ...args: any[]) {
        clearTimeout(timer);
        timer = setTimeout(() => fn.apply(this, args), delay);
    };
};

const _ResizeObserver = window.ResizeObserver;
window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
    constructor(callback: ResizeObserverCallback) {
        callback = debounce(callback, 16);
        super(callback);
    }
} as any;

const debounceError = (type: string) => (event: Event) => {
    const message = (event as ErrorEvent).message || '';
    if (message === 'ResizeObserver loop completed with undelivered notifications.') {
        event.stopImmediatePropagation();
        return false;
    }
    console.error(type, event);
};
window.addEventListener('error', debounceError('error'));

const pinia = createPinia();

const app = createApp(App);
app.use(ArcoVue).use(ArcoVueIcon).use(pinia).use(router);

const themeStore = useThemeStore();
themeStore.setTheme(themeStore.theme);

app.mount("#app");
